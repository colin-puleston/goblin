package uk.ac.manchester.cs.goblin.io.config;

import uk.ac.manchester.cs.mekon_util.xdoc.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.config.*;
import uk.ac.manchester.cs.goblin.io.ontology.*;

/**
 * @author Colin Puleston
 */
class ModelConfigRenderer extends ConfigFileVocab {

	private XNode rootNode;

	private class AttributeRenderer extends CoreAttributeConfigVisitor {

		private XNode parentNode;

		public void visit(SimpleAttributeConfig config) {

			XNode node = renderCommom(config, SIMPLE_ATTRIBUTE_TAG);

			renderEntityIRI(node, LINKING_PROPERTY_ATTR, config.getLinkingPropertyId());

			renderPropertyAttrsCommom(config, node);
		}

		public void visit(AnchoredAttributeConfig config) {

			XNode node = renderCommom(config, ANCHORED_ATTRIBUTE_TAG);

			renderEntityIRI(node, ANCHOR_CONCEPT_ATTR, config.getAnchorConceptId());
			renderEntityIRI(node, SOURCE_PROPERTY_ATTR, config.getSourcePropertyId());
			renderEntityIRI(node, TARGET_PROPERTY_ATTR, config.getTargetPropertyId());

			renderPropertyAttrsCommom(config, node);
		}

		public void visit(HierarchicalAttributeConfig config) {

			XNode node = renderCommom(config, HIERARCHICAL_ATTRIBUTE_TAG);

			node.setValue(HIERARCHICAL_LINKS_OPT_ATTR, config.getLinksOption());
		}

		AttributeRenderer(XNode parentNode) {

			this.parentNode = parentNode;
		}

		private XNode renderCommom(CoreAttributeConfig config, String tag) {

			XNode node = parentNode.addChild(tag);

			renderLabel(node, config.getLabel());

			renderEntityIRI(node, ROOT_TARGET_CONCEPT_ATTR, config.getRootTargetConceptId());

			return node;
		}

		private void renderPropertyAttrsCommom(PropertyAttributeConfig config, XNode node) {

			renderConstraintsOption(config, node);

			AutoGenSpec autoGenSpec = config.getAutoGenSpec();

			if (autoGenSpec != AutoGenSpec.NO_AUTOGEN) {

				renderAutoGenSpec(autoGenSpec, node);
			}
		}

		private void renderConstraintsOption(PropertyAttributeConfig config, XNode node) {

			node.setValue(PROPERTY_ATTR_CONSTRAINTS_OPT_ATTR, config.getConstraintsOption());
		}

		private void renderAutoGenSpec(AutoGenSpec spec, XNode attrNode) {

			XNode specNode = attrNode.addChild(PROPERTY_ATTR_AUTOGEN_SPEC_TAG);

			renderIdPatterns(
				specNode,
				spec.getSourceConceptIdPatterns(),
				SOURCE_CONCEPT_ID_PATTERNS_TAG);

			renderIdPatterns(
				specNode,
				spec.getTargetConceptIdPatterns(),
				TARGET_CONCEPT_ID_PATTERNS_TAG);
		}

		private void renderIdPatterns(XNode parentNode, IdPatterns patterns, String tag) {

			XNode patternsNode = parentNode.addChild(tag);

			renderStringPattern(patternsNode, patterns.getNamePattern(), NAME_PATTERN_TAG);
			renderStringPattern(patternsNode, patterns.getLabelPattern(), LABEL_PATTERN_TAG);
		}

		private void renderStringPattern(XNode parentNode, StringPattern pattern, String tag) {

			XNode patternNode = parentNode.addChild(tag);

			String prefix = pattern.getPrefix();
			String suffix = pattern.getSuffix();

			if (prefix.length() != 0) {

				patternNode.setValue(STRING_PREFIX_ATTR, prefix);
			}

			if (suffix.length() != 0) {

				patternNode.setValue(STRING_SUFFIX_ATTR, suffix);
			}
		}
	}

	ModelConfigRenderer(XNode rootNode) {

		this.rootNode = rootNode;
	}

	void render(ModelConfig model) {

		for (ModelSectionConfig section : model.getSections()) {

			renderSection(section, rootNode.addChild(SECTION_TAG));
		}
	}

	private void renderSection(ModelSectionConfig section, XNode node) {

		renderLabel(node, section.getLabel());

		for (CoreHierarchyConfig hierarchy : section.getHierarchies()) {

			renderHierarchy(hierarchy, node.addChild(HIERARCHY_TAG));
		}
	}

	private void renderHierarchy(CoreHierarchyConfig hierarchy, XNode node) {

		renderLabel(node, hierarchy.getLabel());

		renderEntityIRI(node, ROOT_CONCEPT_ATTR, hierarchy.getRootConceptId());

		node.setValue(USER_EXTENSIBILE_HIERARCHY_ATTR, hierarchy.userExtensibile());
		node.setValue(
				DYNAMIC_ATTR_CONSTRAINTS_OPT_ATTR,
				hierarchy.getDynamicAttributeConstraintsOption());

		for (CoreAttributeConfig attribute : hierarchy.getCoreAttributes()) {

			new AttributeRenderer(node).visit(attribute);
		}
	}

	private void renderLabel(XNode node, String label) {

		node.setValue(ENTITY_LABEL_ATTR, label);
	}

	private void renderEntityIRI(XNode node, String tag, EntityId id) {

		node.setValue(tag, ((CoreId)id).getIRI());
	}
}