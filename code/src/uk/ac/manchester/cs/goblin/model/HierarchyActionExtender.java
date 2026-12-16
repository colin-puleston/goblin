package uk.ac.manchester.cs.goblin.model;

import uk.ac.manchester.cs.goblin.edit.*;

/**
 * @author Colin Puleston
 */
abstract class HierarchyActionExtender {

	static final HierarchyActionExtender NON_EXTENDER = new NonExtender();

	static private class NonExtender extends HierarchyActionExtender {

		EditAction resolveAddAction(
						Concept source,
						EditAction baseAction) {

			return baseAction;
		}

		EditAction resolveRemoveAction(
						Concept source,
						EditAction baseAction) {

			return baseAction;
		}

		EditAction resolveMoveAction(
						Concept source,
						Concept newSourceParent,
						EditAction baseAction) {

			return baseAction;
		}
	}

	boolean active() {

		return this != NON_EXTENDER;
	}

	abstract EditAction resolveAddAction(
							Concept source,
							EditAction baseAction);

	abstract EditAction resolveRemoveAction(
							Concept source,
							EditAction baseAction);

	abstract EditAction resolveMoveAction(
							Concept source,
							Concept newSourceParent,
							EditAction baseAction);
}
