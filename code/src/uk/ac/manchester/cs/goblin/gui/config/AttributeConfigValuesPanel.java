/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2020 University of Manchester
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package uk.ac.manchester.cs.goblin.gui.config;

import java.util.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.config.*;
import uk.ac.manchester.cs.goblin.io.config.*;
import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
class AttributeConfigValuesPanel extends ConfigObjectValuesPanel {

	static private final long serialVersionUID = -1;

	private CoreHierarchyConfig sourceHierarchy;
	private TypeValues values;

	private abstract class TypeValues {

		private TargetHierarchy targetHierarchy;

		private class AttributeTypeInfo extends InfoValue {

			String getTitle() {

				return "Attribute type";
			}

			String get() {

				return getAttributeType().toString();
			}
		}

		private class TargetHierarchy extends HierarchyValue {

			String getTitle() {

				return "Target hierarchy";
			}

			void initialise(CoreAttributeConfig attribute) {

				initialise(attribute.getRootTargetConceptId());
			}

			List<CoreHierarchyConfig> getOptions() {

				List<CoreHierarchyConfig> options = super.getOptions();

				checkDoctorTargetHierarchyOptions(options);

				return options;
			}
		}

		TypeValues() {

			values = this;

			new AttributeTypeInfo();

			targetHierarchy = new TargetHierarchy();
		}

		void initialiseAll(CoreAttributeConfig attribute) {

			targetHierarchy.initialise(attribute);
		}

		abstract void checkDoctorTargetHierarchyOptions(List<CoreHierarchyConfig> options);

		CoreAttributeConfig createAttribute() {

			return createAttribute(getRootTargetConceptId());
		}

		abstract CoreAttributeConfig createAttribute(EntityId rootTargetConceptId);

		void updateAttribute(CoreAttributeConfig config) {

			config.resetRootTargetConceptId(getRootTargetConceptId());
		}

		abstract AttributeType getAttributeType();

		private EntityId getRootTargetConceptId() {

			return targetHierarchy.get().getRootConceptId();
		}
	}

	private abstract class PropertyAttributeValues extends TypeValues {

		AutoGenSpecValue autoGenSpec;
		ConstraintsOptionValue constraintsOption;

		abstract class TargetLinkPropertyId extends PropertyIdValue {

			void configureSelectorDialog(ConfigEntitySelectorDialog dialog) {

				dialog.setExclusionSeedEntityIds(getCurrentSiblingAttributeLinkProperties());
			}

			private List<EntityId> getCurrentSiblingAttributeLinkProperties() {

				List<EntityId> props = new ArrayList<EntityId>();

				for (CoreAttributeConfig attr : sourceHierarchy.getCoreAttributes()) {

					if (attr instanceof SimpleAttributeConfig) {

						props.add(((SimpleAttributeConfig)attr).getLinkingPropertyId());
					}
					else if (attr instanceof AnchoredAttributeConfig) {

						props.add(((AnchoredAttributeConfig)attr).getTargetPropertyId());
					}
				}

				return props;
			}
		}

		private class AutoGenSpecValue extends EditableValue<AutoGenSpec> {

			String getTitle() {

				return "Constraint generation";
			}

			void initialise(PropertyAttributeConfig attribute) {

				initialise(attribute.getAutoGenSpec());
			}

			AutoGenSpec checkInput() {

				AutoGenSpec spec = checkSpecInput();

				return spec != null ? spec : null;
			}

			String valueToText(AutoGenSpec value) {

				return value.autoGenEnabled() ? "AUTO..." : "MANUAL";
			}

			private AutoGenSpec checkSpecInput() {

				return new AutoGenSpecEditDialog(get(), getAttributeLabel()).getInputSpecOrNull();
			}

			private String getAttributeLabel() {

				return getLabelPropertyId().getLabel();
			}
		}

		private class ConstraintsOptionValue extends EnumValue<ConstraintsOption> {

			String getTitle() {

				return "Constraints option";
			}

			void initialise(PropertyAttributeConfig attribute) {

				initialise(attribute.getConstraintsOption());
			}

			ConstraintsOption[] getOptions() {

				if (autoGenSpec.isSet() && autoGenSpec.get().autoGenEnabled()) {

					return ConstraintsOption.autoGenOptions();
				}

				return ConstraintsOption.coreAttributeOptions();
			}
		}

		abstract EntityId getLabelPropertyId();

		void createCommonValues() {

			autoGenSpec = new AutoGenSpecValue();
			constraintsOption = new ConstraintsOptionValue();
		}

		void setCommonValues(PropertyAttributeConfig attribute) {

			autoGenSpec.initialise(attribute);
			constraintsOption.initialise(attribute);
		}

		void updateCommonValues(PropertyAttributeConfig attribute) {

			attribute.resetAutoGenSpec(autoGenSpec.get());
			attribute.resetConstraintsOption(constraintsOption.get());
		}

		void checkDoctorTargetHierarchyOptions(List<CoreHierarchyConfig> options) {

			for (CoreHierarchyConfig option : new ArrayList<CoreHierarchyConfig>(options)) {

				if (option.getExtensibility().none()) {

					options.remove(option);
				}
			}
		}
	}

	private class SimpleAttributeValues extends PropertyAttributeValues {

		private LinkingPropertyId linkingPropertyId;

		private class LinkingPropertyId extends TargetLinkPropertyId {

			String getTitle() {

				return "Linking property";
			}

			void initialise(SimpleAttributeConfig attribute) {

				initialise(attribute.getLinkingPropertyId());
			}
		}

		SimpleAttributeValues() {

			linkingPropertyId = new LinkingPropertyId();

			createCommonValues();
		}

		void initialiseAll(SimpleAttributeConfig attribute) {

			super.initialiseAll(attribute);

			linkingPropertyId.initialise(attribute);

			setCommonValues(attribute);
		}

		EntityId getLabelPropertyId() {

			return linkingPropertyId.get();
		}

		PropertyAttributeConfig createAttribute(EntityId rootTargetConceptId) {

			return sourceHierarchy
					.addSimpleAttribute(
						linkingPropertyId.get(),
						rootTargetConceptId,
						autoGenSpec.get(),
						constraintsOption.get());
		}

		void updateAttribute(CoreAttributeConfig config) {

			SimpleAttributeConfig saConfig = (SimpleAttributeConfig)config;

			super.updateAttribute(saConfig);

			saConfig.resetLinkingPropertyId(linkingPropertyId.get());

			updateCommonValues(saConfig);
		}

		AttributeType getAttributeType() {

			return AttributeType.SIMPLE;
		}
	}

	private class AnchoredAttributeValues extends PropertyAttributeValues {

		private AnchorConceptId anchorConceptId;
		private SourcePropertyId sourcePropertyId;
		private TargetPropertyId targetPropertyId;

		private class AnchorConceptId extends ConceptIdValue {

			String getTitle() {

				return "Anchor concept";
			}

			void initialise(AnchoredAttributeConfig attribute) {

				initialise(attribute.getAnchorConceptId());
			}
		}

		private class SourcePropertyId extends PropertyIdValue {

			String getTitle() {

				return "Source property";
			}

			void initialise(AnchoredAttributeConfig attribute) {

				initialise(attribute.getSourcePropertyId());
			}
		}

		private class TargetPropertyId extends TargetLinkPropertyId {

			String getTitle() {

				return "Target property";
			}

			void initialise(AnchoredAttributeConfig attribute) {

				initialise(attribute.getTargetPropertyId());
			}
		}

		AnchoredAttributeValues() {

			anchorConceptId = new AnchorConceptId();
			sourcePropertyId = new SourcePropertyId();
			targetPropertyId = new TargetPropertyId();

			createCommonValues();
		}

		void initialiseAll(AnchoredAttributeConfig attribute) {

			super.initialiseAll(attribute);

			anchorConceptId.initialise(attribute);
			sourcePropertyId.initialise(attribute);
			targetPropertyId.initialise(attribute);

			setCommonValues(attribute);
		}

		EntityId getLabelPropertyId() {

			return anchorConceptId.get();
		}

		PropertyAttributeConfig createAttribute(EntityId rootTargetConceptId) {

			return sourceHierarchy
					.addAnchoredAttribute(
						anchorConceptId.get(),
						sourcePropertyId.get(),
						targetPropertyId.get(),
						rootTargetConceptId,
						autoGenSpec.get(),
						constraintsOption.get());
		}

		void updateAttribute(CoreAttributeConfig config) {

			AnchoredAttributeConfig aaConfig = (AnchoredAttributeConfig)config;

			super.updateAttribute(aaConfig);

			aaConfig.resetAnchorConceptId(anchorConceptId.get());
			aaConfig.resetSourcePropertyId(sourcePropertyId.get());
			aaConfig.resetTargetPropertyId(targetPropertyId.get());

			updateCommonValues(aaConfig);
		}

		AttributeType getAttributeType() {

			return AttributeType.ANCHORED;
		}
	}

	private class HierarchicalAttributeValues extends TypeValues {

		private LinksOption linksOption;

		private class LinksOption extends EnumValue<HierarchicalLinksOption> {

			String getTitle() {

				return "Hierarchical links option";
			}

			void initialise(HierarchicalAttributeConfig attribute) {

				initialise(attribute.getLinksOption());
			}

			HierarchicalLinksOption[] getOptions() {

				return HierarchicalLinksOption.values();
			}
		}

		HierarchicalAttributeValues() {

			linksOption = new LinksOption();
		}

		void initialiseAll(HierarchicalAttributeConfig attribute) {

			super.initialiseAll(attribute);

			linksOption.initialise(attribute);
		}

		void checkDoctorTargetHierarchyOptions(List<CoreHierarchyConfig> options) {

			options.remove(sourceHierarchy);
		}

		CoreAttributeConfig createAttribute(EntityId rootTargetConceptId) {

			return sourceHierarchy
					.addHierarchicalAttribute(
						rootTargetConceptId,
						linksOption.get());
		}

		void updateAttribute(CoreAttributeConfig config) {

			HierarchicalAttributeConfig haConfig = (HierarchicalAttributeConfig)config;

			super.updateAttribute(haConfig);

			haConfig.resetLinksOption(linksOption.get());
		}

		AttributeType getAttributeType() {

			return AttributeType.HIERARCHICAL;
		}
	}

	private class TypeValuesCreator extends CoreAttributeConfigVisitor {

		public void visit(SimpleAttributeConfig attribute) {

			new SimpleAttributeValues();
		}

		public void visit(AnchoredAttributeConfig attribute) {

			new AnchoredAttributeValues();
		}

		public void visit(HierarchicalAttributeConfig attribute) {

			new HierarchicalAttributeValues();
		}

		TypeValuesCreator(CoreAttributeConfig attribute) {

			visit(attribute);
		}
	}

	private class AttributeValuesInitialiser extends ConfigObjectValuesInitialiser<CoreAttributeConfig> {

		private class TypeValuesInitialiser extends CoreAttributeConfigVisitor {

			public void visit(SimpleAttributeConfig attribute) {

				((SimpleAttributeValues)values).initialiseAll(attribute);
			}

			public void visit(AnchoredAttributeConfig attribute) {

				((AnchoredAttributeValues)values).initialiseAll(attribute);
			}

			public void visit(HierarchicalAttributeConfig attribute) {

				((HierarchicalAttributeValues)values).initialiseAll(attribute);
			}

			TypeValuesInitialiser(CoreAttributeConfig attribute) {

				visit(attribute);
			}
		}

		AttributeValuesInitialiser(CoreAttributeConfig attribute) {

			super(attribute);
		}

		void initialiseValues(CoreAttributeConfig attribute) {

			new TypeValuesInitialiser(attribute);
		}
	}

	AttributeConfigValuesPanel(
		EditManager editManager,
		CoreHierarchyConfig sourceHierarchy,
		AttributeType attributeType) {

		this(editManager, sourceHierarchy);

		switch (attributeType) {

			case SIMPLE:
				new SimpleAttributeValues();
				break;

			case ANCHORED:
				new AnchoredAttributeValues();
				break;

			case HIERARCHICAL:
				new HierarchicalAttributeValues();
				break;
		}

		populate();
	}

	AttributeConfigValuesPanel(
		EditManager editManager,
		CoreHierarchyConfig sourceHierarchy,
		CoreAttributeConfig attribute) {

		this(editManager, sourceHierarchy);

		new TypeValuesCreator(attribute);

		populate(new AttributeValuesInitialiser(attribute));
	}

	CoreAttributeConfig createAttribute() {

		return values.createAttribute();
	}

	void updateAttribute(CoreAttributeConfig config) {

		values.updateAttribute(config);
	}

	private AttributeConfigValuesPanel(
				EditManager editManager,
				CoreHierarchyConfig sourceHierarchy) {

		super(editManager);

		this.sourceHierarchy = sourceHierarchy;
	}
}
