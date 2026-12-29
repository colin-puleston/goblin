package uk.ac.manchester.cs.goblin.config;

import uk.ac.manchester.cs.goblin.model.*;

/**
 * @author Colin Puleston
 */
class CoreAttribute extends Attribute {

	private CoreAttributeConfig config;

	public String getLabel() {

		return config.getLabel();
	}

	public ConstraintsOption getConstraintsOption() {

		return config.getConstraintsOption();
	}

	protected AutoGenSpec getAutoGenSpec() {

		return config.getAutoGenSpec();
	}

	CoreAttribute(Model model, CoreAttributeConfig config) {

		super(
			model.getConcept(config.getRootSourceConceptId()),
			model.getConcept(config.getRootTargetConceptId()));

		this.config = config;
	}

	CoreAttributeConfig getConfig() {

		return config;
	}
}
