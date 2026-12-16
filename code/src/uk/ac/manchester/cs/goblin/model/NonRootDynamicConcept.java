package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
class NonRootDynamicConcept extends Concept {

	private boolean autoGenTarget = false;

	public boolean coreConcept() {

		return false;
	}

	public boolean autoGenTarget() {

		return autoGenTarget;
	}

	public boolean canResetId() {

		return !autoGenTarget;
	}

	public boolean canMove() {

		return !autoGenTarget;
	}

	NonRootDynamicConcept(Hierarchy hierarchy, EntityId conceptId) {

		super(hierarchy, conceptId);
	}

	NonRootDynamicConcept(Concept parent, EntityId conceptId) {

		super(parent, conceptId);
	}

	void setAsAutoGenConcept() {

		autoGenTarget = true;
	}

	Concept createMovedReplacement(Concept newParent) {

		return new NonRootDynamicConcept(this, newParent);
	}

	private NonRootDynamicConcept(Concept replaced, Concept newParent) {

		super(replaced, newParent);
	}
}
