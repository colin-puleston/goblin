package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
class AutoGenConcept extends NoEditNonRootConcept {

	public boolean coreConcept() {

		return false;
	}

	AutoGenConcept(Hierarchy hierarchy, EntityId conceptId) {

		super(hierarchy, conceptId);
	}
}
