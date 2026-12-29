package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public interface SectionSpec {

	public String getLabel();

	public List<? extends CoreHierarchySpec> getCoreHierarchies();
}
