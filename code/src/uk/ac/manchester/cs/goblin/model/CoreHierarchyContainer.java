package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public abstract class CoreHierarchyContainer {

	private List<CoreHierarchy> hierarchies = new ArrayList<CoreHierarchy>();

	public List<CoreHierarchy> getCoreHierarchies() {

		return new ArrayList<CoreHierarchy>(hierarchies);
	}

	public boolean containsConcept(EntityId conceptId) {

		return lookForConcept(conceptId) != null;
	}

	public Concept getConcept(EntityId conceptId) {

		Concept concept = lookForConcept(conceptId);

		if (concept != null) {

			return concept;
		}

		throw new RuntimeException("Cannot find concept: " + conceptId);
	}

	public Concept lookForConcept(EntityId conceptId) {

		for (CoreHierarchy hierarchy : hierarchies) {

			Concept concept = hierarchy.lookForConcept(conceptId);

			if (concept != null) {

				return concept;
			}
		}

		return null;
	}

	void addCoreHierarchy(CoreHierarchy hierarchy) {

		hierarchies.add(hierarchy);
	}
}
