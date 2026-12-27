package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
class ModifierTracker extends EntityTracker<Modifier> {

	ModifierTracker(Modifier modifier) {

		super(modifier);
	}

	ModifierTracker(ModifierTracker template) {

		super(template);
	}

	ModifierTracker copy() {

		return new ModifierTracker(this);
	}
}
