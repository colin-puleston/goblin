package uk.ac.manchester.cs.goblin.config;

import uk.ac.manchester.cs.goblin.model.*;

/**
 * @author Colin Puleston
 */
class ConfigCoreAttribute extends CoreAttribute {

	private CoreAttributeConfig config;

	public CoreAttributeConfig getConfig() {

		return config;
	}

	ConfigCoreAttribute(Model model, CoreAttributeConfig config) {

		super(model, config);

		this.config = config;
	}
}
