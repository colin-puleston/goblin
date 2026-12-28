package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
class ModifierValueHierarchy extends Hierarchy {

	public Extensibility getExtensibility() {

		return Extensibility.ANY;
	}

	public boolean potentiallyHasAttributes() {

		return false;
	}

	public boolean potentiallyHasInwardAttributes() {

		return true;
	}

	public List<Attribute> getCoreAttributes() {

		return Collections.emptyList();
	}

	ModifierValueHierarchy(Model model, EntityId rootConceptId) {

		super(model, rootConceptId, rootConceptId.getLabel());
	}

	RootConcept createRootConcept(EntityId rootConceptId) {

		return new RootDynamicConcept(this, rootConceptId);
	}

	void onModifierAdded(Modifier modifier) {

		throw createNotModifierValuesOpException();
	}

	void onModifierRemoved(Modifier modifier) {

		throw createNotModifierValuesOpException();
	}

	boolean autoGenSource() {

		return false;
	}

	List<Attribute> getAutoGenAttributes() {

		throw createNotModifierValuesOpException();
	}

	HierarchyActionExtender initialiseActionExtender() {

		return HierarchyActionExtender.NON_EXTENDER;
	}

	private RuntimeException createNotModifierValuesOpException() {

		return new RuntimeException("Illegal operation on modifier-value hierarchy");
	}
}
