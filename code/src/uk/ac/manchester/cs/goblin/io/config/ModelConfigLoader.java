package uk.ac.manchester.cs.goblin.io.config;

import java.util.*;

import org.semanticweb.owlapi.model.*;

import uk.ac.manchester.cs.mekon_util.*;
import uk.ac.manchester.cs.mekon_util.xdoc.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.config.*;
import uk.ac.manchester.cs.goblin.io.ontology.*;

/**
 * @author Colin Puleston
 */
class ModelConfigLoader extends ConfigFileVocab {

	private Ontology ontology;

	private ModelConfig model = new ModelConfig();

	private class InternalLoadException extends RuntimeException {

		static private final long serialVersionUID = -1;

		InternalLoadException(String message) {

			super(message);
		}
	}

	private abstract class CoreAttributesLoader {

		void loadAll(ModelSectionConfig section, XNode node) {

			Iterator<CoreHierarchyConfig> hierarchies = section.getHierarchies().iterator();

			for (XNode hierarchyNode : node.getChildren(HIERARCHY_TAG)) {

				loadHierarchyAttributes(hierarchyNode, hierarchies.next());
			}
		}

		abstract String getAttributeTag();

		abstract CoreAttributeConfig loadAttribute(
										XNode node,
										CoreHierarchyConfig hierarchy,
										EntityId rootTgtId);

		private void loadHierarchyAttributes(XNode hierarchyNode, CoreHierarchyConfig hierarchy) {

			for (XNode attributeNode : hierarchyNode.getChildren(getAttributeTag())) {

				loadAttribute(attributeNode, hierarchy);
			}
		}

		private void loadAttribute(XNode node, CoreHierarchyConfig hierarchy) {

			EntityId rootTgtId = getRootTargetConceptId(node);
			CoreAttributeConfig attr = loadAttribute(node, hierarchy, rootTgtId);

			String label = getEntityLabelOrNull(node);

			if (label != null) {

				attr.resetLabel(label);
			}
		}
	}

	private abstract class PropertyAttributesLoader extends CoreAttributesLoader {

		CoreAttributeConfig loadAttribute(
								XNode node,
								CoreHierarchyConfig hierarchy,
								EntityId rootTgtId) {

			ConstraintsOption constOpt = getConstraintsOption(node);
			AutoGenSpec autoGen = checkForAutoGenSpec(node);

			return loadPropertyAttribute(node, hierarchy, rootTgtId, autoGen, constOpt);
		}

		abstract PropertyAttributeConfig loadPropertyAttribute(
											XNode node,
											CoreHierarchyConfig hierarchy,
											EntityId rootTgtId,
											AutoGenSpec autoGenSpec,
											ConstraintsOption constraintsOption);

		private ConstraintsOption getConstraintsOption(XNode node) {

			return node.getEnum(
						PROPERTY_ATTR_CONSTRAINTS_OPT_ATTR,
						ConstraintsOption.class);
		}

		private AutoGenSpec checkForAutoGenSpec(XNode attrNode) {

			XNode specNode = attrNode.getChildOrNull(PROPERTY_ATTR_AUTOGEN_SPEC_TAG);

			if (specNode != null) {

				IdPatterns tgtPatterns = checkForTargetConceptIdPatterns(specNode);

				if (!tgtPatterns.coreOnlyPatterns()) {

					IdPatterns srcPatterns = checkForSourceConceptIdPatterns(specNode);

					if (srcPatterns.coreOnlyPatterns()) {

						return new AutoGenSpec(tgtPatterns);
					}

					return new AutoGenSpec(srcPatterns, tgtPatterns);
				}
			}

			return AutoGenSpec.NO_AUTOGEN;
		}

		private IdPatterns checkForSourceConceptIdPatterns(XNode specNode) {

			return checkForIdPatterns(specNode, SOURCE_CONCEPT_ID_PATTERNS_TAG);
		}

		private IdPatterns checkForTargetConceptIdPatterns(XNode specNode) {

			return checkForIdPatterns(specNode, TARGET_CONCEPT_ID_PATTERNS_TAG);
		}

		private IdPatterns checkForIdPatterns(XNode parentNode, String tag) {

			XNode patternsNode = parentNode.getChildOrNull(tag);

			if (patternsNode != null) {

				StringPattern name = checkForStringPattern(patternsNode, NAME_PATTERN_TAG);

				if (!name.coreOnlyPattern()) {

					StringPattern label = checkForStringPattern(patternsNode, LABEL_PATTERN_TAG);

					if (!label.coreOnlyPattern()) {

						return new IdPatterns(name, label);
					}
				}
			}

			return IdPatterns.CORE_ONLY_PATTERNS;
		}

		private StringPattern checkForStringPattern(XNode parentNode, String tag) {

			XNode patternNode = parentNode.getChildOrNull(tag);

			if (patternNode != null) {

				String prefix = patternNode.getString(STRING_PREFIX_ATTR, "");
				String suffix = patternNode.getString(STRING_SUFFIX_ATTR, "");

				if (prefix.length() != 0 || suffix.length() != 0) {

					return new StringPattern(prefix, suffix);
				}
			}

			return StringPattern.CORE_ONLY_PATTERN;
		}
	}

	private class SimpleAttributesLoader extends PropertyAttributesLoader {

		SimpleAttributesLoader(ModelSectionConfig section, XNode node) {

			loadAll(section, node);
		}

		String getAttributeTag() {

			return SIMPLE_ATTRIBUTE_TAG;
		}

		PropertyAttributeConfig loadPropertyAttribute(
									XNode node,
									CoreHierarchyConfig hierarchy,
									EntityId rootTgtId,
									AutoGenSpec autoGenSpec,
									ConstraintsOption constraintsOption) {

			EntityId linkProp = getPropertyId(node, LINKING_PROPERTY_ATTR);

			return hierarchy.addSimpleAttribute(
								linkProp,
								rootTgtId,
								autoGenSpec,
								constraintsOption);
		}
	}

	private class AnchoredAttributesLoader extends PropertyAttributesLoader {

		AnchoredAttributesLoader(ModelSectionConfig section, XNode node) {

			loadAll(section, node);
		}

		String getAttributeTag() {

			return ANCHORED_ATTRIBUTE_TAG;
		}

		PropertyAttributeConfig loadPropertyAttribute(
									XNode node,
									CoreHierarchyConfig hierarchy,
									EntityId rootTgtId,
									AutoGenSpec autoGenSpec,
									ConstraintsOption constraintsOption) {

			EntityId anchor = getConceptId(node, ANCHOR_CONCEPT_ATTR);

			EntityId srcProp = getPropertyId(node, SOURCE_PROPERTY_ATTR);
			EntityId tgtProp = getPropertyId(node, TARGET_PROPERTY_ATTR);

			return hierarchy.addAnchoredAttribute(
								anchor,
								srcProp,
								tgtProp,
								rootTgtId,
								autoGenSpec,
								constraintsOption);
		}
	}

	private class HierarchicalAttributesLoader extends CoreAttributesLoader {

		private KListMap<CoreHierarchyConfig, Link> linksBySource
						= new KListMap<CoreHierarchyConfig, Link>();

		private KSetMap<CoreHierarchyConfig, EntityId> targetConstraintProperties
						= new KSetMap<CoreHierarchyConfig, EntityId>();

		private class Link {

			private CoreHierarchyConfig source;
			private CoreHierarchyConfig target;

			private Set<EntityId> sourceConstraintProperties;

			private class LinkSpecException extends InternalLoadException {

				static private final long serialVersionUID = -1;

				LinkSpecException(String specificMsg) {

					super(
						"Cannot create hierarchical attribute: "
						+ describeAttribute()
						+ ": " + specificMsg);
				}
			}

			Link(CoreHierarchyConfig source, CoreHierarchyConfig target) {

				this.source = source;
				this.target = target;

				sourceConstraintProperties = getAllConstraintProperties(source);

				checkNonIdentialHierarchies();
			}

			void recursivelyCheckNoPropertyConstraintLoops() {

				recursivelyCheckNoPropertyConstraintLoops(target);
			}

			private void recursivelyCheckNoPropertyConstraintLoops(CoreHierarchyConfig testTarget) {

				checkNoPropertyConstraintLoops(testTarget);

				for (Link link : linksBySource.getList(testTarget)) {

					recursivelyCheckNoPropertyConstraintLoops(link.target);
				}
			}

			private void checkNonIdentialHierarchies() {

				if (source == target) {

					throw new LinkSpecException(
								"Source and target hierarchies cannot be identical");
				}
			}

			private void checkNoPropertyConstraintLoops(CoreHierarchyConfig testTarget) {

				Set<EntityId> commonProps = findCommonPropConstraintsWithSource(testTarget);

				if (!commonProps.isEmpty()) {

					throw new LinkSpecException(
								"Potential conflicting constraints on properties: "
								+ commonProps);
				}
			}

			private Set<EntityId> findCommonPropConstraintsWithSource(CoreHierarchyConfig testTarget) {

				Set<EntityId> tgtConstProps = targetConstraintProperties.getSet(testTarget);
				Set<EntityId> commonProps = new HashSet<EntityId>(tgtConstProps);

				commonProps.retainAll(sourceConstraintProperties);

				return commonProps;
			}

			private String describeAttribute() {

				return "[" + getRootLabel(source) + " -> " + getRootLabel(target) + "]";
			}

			private String getRootLabel(CoreHierarchyConfig hierarchy) {

				return hierarchy.getRootConceptId().getLabel();
			}
		}

		private class ConstraintPropertyCollector extends CoreAttributeConfigVisitor {

			final Set<EntityId> properties = new HashSet<EntityId>();

			public void visit(SimpleAttributeConfig config) {

				properties.add(config.getLinkingPropertyId());
			}

			public void visit(AnchoredAttributeConfig config) {

				properties.add(config.getTargetPropertyId());
			}

			public void visit(HierarchicalAttributeConfig config) {
			}

			ConstraintPropertyCollector(CoreHierarchyConfig hierarchy) {

				for (CoreAttributeConfig attribute : hierarchy.getCoreAttributes()) {

					visit(attribute);
				}
			}
		}

		HierarchicalAttributesLoader(ModelSectionConfig section, XNode node) {

			loadAll(section, node);

			for (CoreHierarchyConfig source : linksBySource.keySet()) {

				for (Link link : linksBySource.getList(source)) {

					link.recursivelyCheckNoPropertyConstraintLoops();
				}
			}
		}

		CoreAttributeConfig loadAttribute(
								XNode node,
								CoreHierarchyConfig hierarchy,
								EntityId rootTgtId) {

			addLink(hierarchy, model.getHierarchy(rootTgtId));

			HierarchicalLinksOption linksOpt = getHierarchicalLinksOption(node);

			return hierarchy.addHierarchicalAttribute(rootTgtId, linksOpt);
		}

		String getAttributeTag() {

			return HIERARCHICAL_ATTRIBUTE_TAG;
		}

		private void addLink(CoreHierarchyConfig source, CoreHierarchyConfig target) {

			linksBySource.add(source, new Link(source, target));
			targetConstraintProperties.addAll(target, getAllConstraintProperties(target));
		}

		private Set<EntityId> getAllConstraintProperties(CoreHierarchyConfig hierarchy) {

			return new ConstraintPropertyCollector(hierarchy).properties;
		}
	}

	ModelConfigLoader(Ontology ontology) {

		this.ontology = ontology;
	}

	ModelConfig load(XNode rootNode) throws BadConfigException {

		try {

			loadHierarchies(rootNode);
			loadAttributes(rootNode);
		}
		catch (XDocumentException e) {

			throw new BadConfigException(e);
		}
		catch (InternalLoadException e) {

			throw new BadConfigException(e);
		}

		return model;
	}

	private void loadHierarchies(XNode rootNode) {

		for (XNode sectionNode : rootNode.getChildren(SECTION_TAG)) {

			loadHierarchies(addSection(sectionNode), sectionNode);
		}
	}

	private void loadHierarchies(ModelSectionConfig section, XNode node) {

		for (XNode hierarchyNode : node.getChildren(HIERARCHY_TAG)) {

			loadHierarchy(section, hierarchyNode);
		}
	}

	private void loadHierarchy(ModelSectionConfig section, XNode node) {

		CoreHierarchyConfig hierarchy = section.addHierarchy(
											getRootConceptId(node),
											getHierarchyExtensibility(node),
											getDynamicAttributeConstraintsOption(node));

		String label = getEntityLabelOrNull(node);

		if (label != null) {

			hierarchy.resetLabel(label);
		}
	}

	private void loadAttributes(XNode rootNode) {

		Iterator<ModelSectionConfig> sections = model.getSections().iterator();

		for (XNode sectionNode : rootNode.getChildren(SECTION_TAG)) {

			ModelSectionConfig section = sections.next();

			new SimpleAttributesLoader(section, sectionNode);
			new AnchoredAttributesLoader(section, sectionNode);
			new HierarchicalAttributesLoader(section, sectionNode);
		}
	}

	private ModelSectionConfig addSection(XNode node) {

		String label = getEntityLabelOrNull(node);

		return label != null ? model.addSection(label) : model.getSingleSectionModeSection();
	}

	private String getEntityLabel(XNode node) {

		return node.getString(ENTITY_LABEL_ATTR);
	}

	private String getEntityLabelOrNull(XNode node) {

		return node.getString(ENTITY_LABEL_ATTR, null);
	}

	private EntityId getRootConceptId(XNode node) {

		return getPropertyId(node, ROOT_CONCEPT_ATTR);
	}

	private EntityId getRootTargetConceptId(XNode node) {

		return getConceptId(node, ROOT_TARGET_CONCEPT_ATTR);
	}

	private Extensibility getHierarchyExtensibility(XNode node) {

		return node.getEnum(
					EXTENSIBILITY_ATTR,
					Extensibility.class,
					Extensibility.USER_AND_AUTO);
	}

	private ConstraintsOption getDynamicAttributeConstraintsOption(XNode node) {

		return node.getEnum(
					DYNAMIC_ATTR_CONSTRAINTS_OPT_ATTR,
					ConstraintsOption.class,
					ConstraintsOption.NONE);
	}

	private HierarchicalLinksOption getHierarchicalLinksOption(XNode node) {

		return node.getEnum(HIERARCHICAL_LINKS_OPT_ATTR, HierarchicalLinksOption.class);
	}

	private EntityId getConceptId(XNode node, String tag) {

		return getCoreId(ontology.getClass(getIRI(node, tag)));
	}

	private EntityId getPropertyId(XNode node, String tag) {

		return getCoreId(ontology.getObjectProperty(getIRI(node, tag)));
	}

	private EntityId getCoreId(OWLEntity entity) {

		return new CoreId(entity.getIRI(), ontology.lookForLabel(entity));
	}

	private IRI getIRI(XNode node, String tag) {

		return IRI.create(node.getURI(tag));
	}
}