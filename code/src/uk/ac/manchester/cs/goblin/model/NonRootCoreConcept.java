package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
class NonRootCoreConcept extends NoEditNonRootConcept {

	public boolean coreConcept() {

		return true;
	}

	NonRootCoreConcept(Hierarchy hierarchy, EntityId conceptId) {

		super(hierarchy, conceptId);
	}
}
