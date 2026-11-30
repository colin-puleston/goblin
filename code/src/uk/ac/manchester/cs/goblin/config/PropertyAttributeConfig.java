package uk.ac.manchester.cs.goblin.config;

import uk.ac.manchester.cs.goblin.model.*;

/**
 * @author Colin Puleston
 */
public abstract class PropertyAttributeConfig extends CoreAttributeConfig {

	private DataField<ConstraintsOption> constraintsOption;
	private DataField<AutoGenSpec> autoGenSpec
		= new DataField<AutoGenSpec>(AutoGenSpec.NO_AUTOGEN);

	public void resetConstraintsOption(ConstraintsOption option) {

		checkValidConstraintsOption(option);

		constraintsOption.set(option);
	}

	public void specifyAutoGen(AutoGenSpec spec) {

		autoGenSpec.set(spec);
	}

	public ConstraintsOption getConstraintsOption() {

		return constraintsOption.get();
	}

	public AutoGenSpec getAutoGenSpec() {

		return autoGenSpec.get();
	}

	PropertyAttributeConfig(
		String label,
		CoreHierarchyConfig sourceHierarchy,
		EntityId rootTargetConceptId,
		ConstraintsOption constraintsOption) {

		super(label, sourceHierarchy, rootTargetConceptId);

		checkValidConstraintsOption(constraintsOption);

		this.constraintsOption = new DataField<ConstraintsOption>(constraintsOption);
	}

	private void checkValidConstraintsOption(ConstraintsOption option) {

		if (option == ConstraintsOption.NONE) {

			throw new RuntimeException(
						"Cannot create attribute \"" + getLabel() + "\""
						+ " with constraints option: " + option);
		}
	}
}
