package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public class InitialAutoGenResults {

	private List<Attribute> updateSources = new ArrayList<Attribute>();

	public boolean anyAutoUpdates() {

		return !updateSources.isEmpty();
	}

	public List<Attribute> getUpdateSources() {

		return new ArrayList<Attribute>(updateSources);
	}

	void checkAddUpdateSource(Attribute attribute) {

		if (!updateSources.contains(attribute)) {

			updateSources.add(attribute);
		}
	}
}
