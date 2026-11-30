package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
abstract class NoEditNonRootConcept extends Concept {

	public boolean canResetId() {

		return false;
	}

	public boolean canMove() {

		return false;
	}

	NoEditNonRootConcept(Hierarchy hierarchy, EntityId conceptId) {

		super(hierarchy, conceptId);
	}

	Concept createMovedReplacement(Concept newParent) {

		throw createInvalidOperationException();
	}
}
