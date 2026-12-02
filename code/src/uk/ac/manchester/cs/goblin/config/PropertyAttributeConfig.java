package uk.ac.manchester.cs.goblin.config;

import uk.ac.manchester.cs.goblin.edit.*;
import uk.ac.manchester.cs.goblin.model.*;

/**
 * @author Colin Puleston
 */
public abstract class PropertyAttributeConfig extends CoreAttributeConfig {

	private DataField<ConstraintsOption> constraintsOption;
	private DataField<AutoGenSpec> autoGenSpec;

	public void resetAutoGenSpec(AutoGenSpec spec) {

		ConstraintsOption constsOpt = constraintsOption.get();

		if (spec.autoGenEnabled() && !constsOpt.autoGenOption()) {

			CompoundEditAction compoundAction = new CompoundEditAction();
			ConstraintsOption newConstsOpt = constraintsOption.get().toAutoGenOption();

			constraintsOption.includeSetAction(compoundAction, newConstsOpt);
			autoGenSpec.includeSetAction(compoundAction, spec);

			getEditActions().perform(compoundAction);
		}
		else {

			autoGenSpec.set(spec);
		}
	}

	public void resetConstraintsOption(ConstraintsOption option) {

		constraintsOption.set(option);

		checkValidConstraintsOption();
	}

	public AutoGenSpec getAutoGenSpec() {

		return autoGenSpec.get();
	}

	public ConstraintsOption getConstraintsOption() {

		return constraintsOption.get();
	}

	PropertyAttributeConfig(
		String label,
		CoreHierarchyConfig sourceHierarchy,
		EntityId rootTargetConceptId,
		AutoGenSpec autoGenSpec,
		ConstraintsOption constraintsOption) {

		super(label, sourceHierarchy, rootTargetConceptId);

		this.autoGenSpec = new DataField<AutoGenSpec>(autoGenSpec);
		this.constraintsOption = new DataField<ConstraintsOption>(constraintsOption);

		checkValidConstraintsOption();
	}

	private void checkValidConstraintsOption() {

		ConstraintsOption option = constraintsOption.get();

		if (option == ConstraintsOption.NONE) {

			createConstraintsOptionException(option, "");
		}

		if (autoGenSpec.get().autoGenEnabled() && !option.autoGenOption()) {

			createConstraintsOptionException(
				option,
				": Incompatible with enabled auto-generation");
		}
	}

	private void createConstraintsOptionException(ConstraintsOption option, String extraMsg) {

		throw new RuntimeException(
					" Cannot set constraints option: " + option
					+ " for attribute \"" + getLabel() + "\""
					+ extraMsg);
	}
}
