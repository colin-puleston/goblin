package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public class ModelSection extends CoreHierarchyContainer {

	private Model model;
	private String label;

	public String getLabel() {

		return label;
	}

	ModelSection(Model model, ModelSectionSpec spec) {

		this.model = model;

		label = spec.getLabel();

		for (CoreHierarchySpec hierarchySpec : spec.getCoreHierarchies()) {

			addHierarchy(new CoreHierarchy(model, hierarchySpec));
		}
	}

	void addCoreAttributes(ModelSectionSpec spec) {

		List<CoreHierarchy> hierarchies = getCoreHierarchies();
		List<? extends CoreHierarchySpec> hierarchySpecs = spec.getCoreHierarchies();

		for (int i = 0 ; i < hierarchies.size() ; i++) {

			hierarchies.get(i).addCoreAttributes(hierarchySpecs.get(i));
		}
	}

	private void addHierarchy(CoreHierarchy hierarchy) {

		addCoreHierarchy(hierarchy);
		model.addCoreHierarchy(hierarchy);
	}
}
