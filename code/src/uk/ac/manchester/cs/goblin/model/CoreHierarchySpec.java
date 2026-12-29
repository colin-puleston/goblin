package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public interface CoreHierarchySpec {

	public EntityId getRootConceptId();

	public String getLabel();

	public Extensibility getExtensibility();

	public boolean modifiersEnabled();

	public List<Attribute> createModelCoreAttributes(Model model);
}
