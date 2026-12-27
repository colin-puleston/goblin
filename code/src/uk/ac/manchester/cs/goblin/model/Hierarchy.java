package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public abstract class Hierarchy {

	private Model model;
	private String label;

	private RootConcept rootConcept;

	private List<Attribute> inwardCoreAttributes = new ArrayList<Attribute>();

	public void setLabel(String label) {

		this.label = label;
	}

	public abstract void setModifierConstraints(ConstraintsOption constraintsOption);

	public abstract void addCoreAttribute(Attribute attribute);

	public abstract void addListener(HierarchyListener listener);

	public abstract void removeListener(HierarchyListener listener);

	public Model getModel() {

		return model;
	}

	public String getLabel() {

		return label;
	}

	public abstract Extensibility getExtensibility();

	public Concept getRootConcept() {

		return rootConcept;
	}

	public boolean hasRootConcept(EntityId conceptId) {

		return rootConcept.getConceptId().equals(conceptId);
	}

	public boolean containsConcept(EntityId conceptId) {

		return lookForConcept(conceptId) != null;
	}

	public Concept getConcept(EntityId conceptId) {

		Concept concept = lookForConcept(conceptId);

		if (concept == null) {

			throw new RuntimeException("Cannot find concept: " + conceptId);
		}

		return concept;
	}

	public Concept lookForConcept(EntityId conceptId) {

		return rootConcept.lookForConceptDownwards(conceptId);
	}

	public boolean potentiallyHasAttributes() {

		return hasCoreAttributes() || modifiersEnabled();
	}

	public abstract List<Attribute> getAllAttributes();

	public abstract boolean hasCoreAttributes();

	public abstract List<Attribute> getCoreAttributes();

	public abstract Attribute getCoreAttribute(String label);

	public boolean potentiallyHasInwardAttributes() {

		return hasInwardCoreAttributes();
	}

	public boolean hasInwardCoreAttributes() {

		return !inwardCoreAttributes.isEmpty();
	}

	public List<Attribute> getInwardCoreAttributes() {

		return new ArrayList<Attribute>(inwardCoreAttributes);
	}

	public boolean modifiersEnabled() {

		return false;
	}

	public boolean hasModifiers() {

		return false;
	}

	public List<Modifier> getModifiers() {

		return Collections.emptyList();
	}

	Hierarchy(Model model, EntityId rootConceptId, String label) {

		this.model = model;
		this.label = label;

		rootConcept = createRootConcept(rootConceptId);
	}

	abstract RootConcept createRootConcept(EntityId rootConceptId);

	void addInwardCoreAttribute(Attribute attribute) {

		inwardCoreAttributes.add(attribute);
	}

	abstract ConstraintsOption getModifierConstraintsOption();

	abstract void onAddedModifier(Modifier modifier);

	abstract void onRemovedModifier(Modifier modifier);

	abstract boolean autoGenSource();

	abstract List<Attribute> getAutoGenAttributes();

	abstract HierarchyActionExtender initialiseActionExtender();
}
