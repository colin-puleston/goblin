package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public interface ModelSpec {

	public List<? extends ModelSectionSpec> getSections();
}
