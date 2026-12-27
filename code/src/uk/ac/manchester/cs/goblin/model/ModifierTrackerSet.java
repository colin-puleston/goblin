package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
class ModifierTrackerSet extends EntityTrackerSet<Modifier, ModifierTracker> {

	ModifierTrackerSet() {
	}

	ModifierTrackerSet(Collection<Modifier> attributes) {

		super(attributes);
	}

	ModifierTrackerSet copy() {

		return new ModifierTrackerSet(this);
	}

	ModifierTracker toTracker(Modifier modifier) {

		return new ModifierTracker(modifier);
	}

	private ModifierTrackerSet(ModifierTrackerSet template) {

		super(template);
	}
}
