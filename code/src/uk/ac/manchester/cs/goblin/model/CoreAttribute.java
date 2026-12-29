package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public abstract class CoreAttribute extends Attribute {

	private String label;
	private ConstraintsOption constraintsOption;
	private AutoGenSpec autoGenSpec;

	public String getLabel() {

		return label;
	}

	public ConstraintsOption getConstraintsOption() {

		return constraintsOption;
	}

	protected CoreAttribute(Model model, CoreAttributeSpec spec) {

		super(
			model.getConcept(spec.getRootSourceConceptId()),
			model.getConcept(spec.getRootTargetConceptId()));

		label = spec.getLabel();
		constraintsOption = spec.getConstraintsOption();
		autoGenSpec = spec.getAutoGenSpec();
	}

	protected AutoGenSpec getAutoGenSpec() {

		return autoGenSpec;
	}
}
