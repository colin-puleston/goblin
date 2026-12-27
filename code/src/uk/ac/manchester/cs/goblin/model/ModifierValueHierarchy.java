package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
class ModifierValueHierarchy extends Hierarchy {

	public void addCoreAttribute(Attribute attribute) {

		throw createNotModifierValuesOpException();
	}

	public void setModifierConstraints(ConstraintsOption constraintsOption) {

		throw createNotModifierValuesOpException();
	}

	public void addListener(HierarchyListener listener) {

		throw createNotModifierValuesOpException();
	}

	public void removeListener(HierarchyListener listener) {

		throw createNotModifierValuesOpException();
	}

	public boolean potentiallyHasInwardAttributes() {

		return true;
	}

	public Extensibility getExtensibility() {

		return Extensibility.ANY;
	}

	public List<Attribute> getAllAttributes() {

		return Collections.emptyList();
	}

	public boolean hasCoreAttributes() {

		return false;
	}

	public List<Attribute> getCoreAttributes() {

		return Collections.emptyList();
	}

	public Attribute getCoreAttribute(String label) {

		throw createNotModifierValuesOpException();
	}

	ModifierValueHierarchy(Model model, EntityId rootConceptId) {

		super(model, rootConceptId, rootConceptId.getLabel());
	}

	RootConcept createRootConcept(EntityId rootConceptId) {

		return new RootDynamicConcept(this, rootConceptId);
	}

	ConstraintsOption getModifierConstraintsOption() {

		throw createNotModifierValuesOpException();
	}

	void onAddedModifier(Modifier modifier) {

		throw createNotModifierValuesOpException();
	}

	void onRemovedModifier(Modifier modifier) {

		throw createNotModifierValuesOpException();
	}

	boolean autoGenSource() {

		throw createNotModifierValuesOpException();
	}

	List<Attribute> getAutoGenAttributes() {

		throw createNotModifierValuesOpException();
	}

	HierarchyActionExtender initialiseActionExtender() {

		return HierarchyActionExtender.NON_EXTENDER;
	}

	private RuntimeException createNotModifierValuesOpException() {

		return new RuntimeException("Illegal operation on dynamic-value hierarchy: " + getLabel());
	}
}
