package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
class NonRootDynamicConcept extends Concept {

	private boolean autoGenConcept = false;

	public boolean coreConcept() {

		return false;
	}

	public boolean autoGenConcept() {

		return autoGenConcept;
	}

	public boolean canResetId() {

		return !autoGenConcept;
	}

	public boolean canMove() {

		return !autoGenConcept;
	}

	NonRootDynamicConcept(Hierarchy hierarchy, EntityId conceptId) {

		super(hierarchy, conceptId);
	}

	NonRootDynamicConcept(Concept parent, EntityId conceptId) {

		super(parent, conceptId);
	}

	void setAsAutoGenConcept() {

		autoGenConcept = true;
	}

	Concept createMovedReplacement(Concept newParent) {

		return new NonRootDynamicConcept(this, newParent);
	}

	private NonRootDynamicConcept(Concept replaced, Concept newParent) {

		super(replaced, newParent);
	}
}
