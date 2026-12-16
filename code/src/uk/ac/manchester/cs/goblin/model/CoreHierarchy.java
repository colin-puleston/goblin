package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public class CoreHierarchy extends Hierarchy {

	private Extensibility extensibility = Extensibility.NONE;
	private ConstraintsOption dynamicAttributeConstraintsOption = ConstraintsOption.NONE;

	private List<Attribute> coreAttributes = new ArrayList<Attribute>();
	private List<Attribute> autoGenAttributes = new ArrayList<Attribute>();

	private List<HierarchyListener> listeners = new ArrayList<HierarchyListener>();

	public CoreHierarchy(Model model, EntityId rootConceptId, String label) {

		super(model, rootConceptId, label);
	}

	public void setExtensibility(Extensibility extensibility) {

		this.extensibility = extensibility;
	}

	public void setDynamicAttributeConstraints(ConstraintsOption option) {

		dynamicAttributeConstraintsOption = option;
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

		attributes.addAll(getDynamicAttributes());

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

	public boolean dynamicAttributesEnabled() {

		return dynamicAttributeConstraintsOption != ConstraintsOption.NONE;
	}

	public boolean hasDynamicAttributes() {

		return !getDynamicAttributes().isEmpty();
	}

	public List<DynamicAttribute> getDynamicAttributes() {

		if (dynamicAttributesEnabled()) {

			return getRootConcept().getDynamicAttributesDownwards();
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

	ConstraintsOption getDynamicAttributeConstraintsOption() {

		return dynamicAttributeConstraintsOption;
	}

	void onAddedDynamicAttribute(DynamicAttribute attribute) {

		for (HierarchyListener listener : copyListeners()) {

			listener.onAddedDynamicAttribute(attribute);
		}
	}

	void onRemovedDynamicAttribute(DynamicAttribute attribute) {

		for (HierarchyListener listener : copyListeners()) {

			listener.onRemovedDynamicAttribute(attribute);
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
