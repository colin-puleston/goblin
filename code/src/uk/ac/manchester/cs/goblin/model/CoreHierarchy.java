package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public class CoreHierarchy extends Hierarchy {

	private Extensibility extensibility = Extensibility.NONE;
	private ConstraintsOption modifierConstraintsOption = ConstraintsOption.NONE;

	private List<Attribute> coreAttributes = new ArrayList<Attribute>();
	private List<Attribute> autoGenAttributes = new ArrayList<Attribute>();

	private List<HierarchyListener> listeners = new ArrayList<HierarchyListener>();

	public CoreHierarchy(Model model, EntityId rootConceptId, String label) {

		super(model, rootConceptId, label);
	}

	public void setExtensibility(Extensibility extensibility) {

		this.extensibility = extensibility;
	}

	public void setModifierConstraints(ConstraintsOption option) {

		modifierConstraintsOption = option;
	}

	public void addCoreAttribute(Attribute attribute) {

		coreAttributes.add(attribute);

		attribute.initialiseAsCoreAttribute();
	}

	public void addListener(HierarchyListener listener) {

		listeners.add(listener);
	}

	public void removeListener(HierarchyListener listener) {

		listeners.remove(listener);
	}

	public Extensibility getExtensibility() {

		return extensibility;
	}

	public List<Attribute> getAllAttributes() {

		List<Attribute> attributes = getCoreAttributes();

		attributes.addAll(getModifiers());

		return attributes;
	}

	public boolean hasCoreAttributes() {

		return !coreAttributes.isEmpty();
	}

	public List<Attribute> getCoreAttributes() {

		return new ArrayList<Attribute>(coreAttributes);
	}

	public Attribute getCoreAttribute(String label) {

		for (Attribute attribute : coreAttributes) {

			if (attribute.getLabel().equals(label)) {

				return attribute;
			}
		}

		throw new RuntimeException("Cannot find core-attribute: " + label);
	}

	public boolean modifiersEnabled() {

		return modifierConstraintsOption != ConstraintsOption.NONE;
	}

	public boolean hasModifiers() {

		return !getModifiers().isEmpty();
	}

	public List<Modifier> getModifiers() {

		if (modifiersEnabled()) {

			return getRootConcept().getModifiersDownwards();
		}

		return Collections.emptyList();
	}

	RootConcept createRootConcept(EntityId rootConceptId) {

		return new RootCoreConcept(this, rootConceptId);
	}

	void initialiseAutoGeneration() {

		for (Attribute attribute : coreAttributes) {

			if (attribute.autoGenEnabled()) {

				autoGenAttributes.add(attribute);
			}
		}
	}

	ConstraintsOption getModifierConstraintsOption() {

		return modifierConstraintsOption;
	}

	void onAddedModifier(Modifier modifier) {

		for (HierarchyListener listener : copyListeners()) {

			listener.onAddedModifier(modifier);
		}
	}

	void onRemovedModifier(Modifier modifier) {

		for (HierarchyListener listener : copyListeners()) {

			listener.onRemovedModifier(modifier);
		}
	}

	boolean autoGenSource() {

		return !autoGenAttributes.isEmpty();
	}

	List<Attribute> getAutoGenAttributes() {

		return autoGenAttributes;
	}

	HierarchyActionExtender initialiseActionExtender() {

		return autoGenSource()
				? new HierarchyAutoGenerator()
				: HierarchyActionExtender.NON_EXTENDER;
	}

	private List<HierarchyListener> copyListeners() {

		return new ArrayList<HierarchyListener>(listeners);
	}
}
