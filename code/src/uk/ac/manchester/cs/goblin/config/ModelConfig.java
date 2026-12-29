package uk.ac.manchester.cs.goblin.config;

import java.util.*;

import uk.ac.manchester.cs.goblin.model.*;

/**
 * @author Colin Puleston
 */
public class ModelConfig extends ConfigObject<ModelConfig> implements ModelSpec {

	static private final String SINGLE_SECTION_MODEL_LABEL = "SINGLE SECTION MODEL";

	private DataArray<SectionConfig> sections = new DataArray<SectionConfig>();

	private ConfigEditActions editActions = new ConfigEditActions();

	public ModelConfig() {

		addSection(SINGLE_SECTION_MODEL_LABEL);
	}

	public void toSingleSectionMode() {

		if (singleSectionMode()) {

			throw new RuntimeException("Not a multi-section model!");
		}

		replaceSingleSection(SINGLE_SECTION_MODEL_LABEL);
	}

	public void toMultiSectionMode(String initialSectionLabel) {

		if (!singleSectionMode()) {

			throw new RuntimeException("Not a single-section model!");
		}

		replaceSingleSection(initialSectionLabel);
	}

	public SectionConfig addSection(String label) {

		SectionConfig section = new SectionConfig(this, label);
		SectionConfig ssmSection = getSingleSectionModeSectionOrNull();

		if (ssmSection != null) {

			if (ssmSection.hasHierarchies()) {

				throw new RuntimeException("Cannot add new section to single-section model!");
			}

			sections.replace(section);
		}
		else {

			sections.add(section);
		}

		return section;
	}

	public void removeSection(SectionConfig section) {

		sections.remove(section);
	}

	public void reorderSections(List<SectionConfig> reorderedSections) {

		sections.reorder(reorderedSections);
	}

	public boolean singleSectionMode() {

		return getSingleSectionModeSectionOrNull() != null;
	}

	public List<SectionConfig> getSections() {

		return sections.copy();
	}

	public SectionConfig getSingleSectionModeSection() {

		SectionConfig section = getSingleSectionModeSectionOrNull();

		if (section != null) {

			return section;
		}

		throw new RuntimeException("Not a single-section model!");
	}

	public List<CoreHierarchyConfig> getHierarchies() {

		List<CoreHierarchyConfig> hierarchies = new ArrayList<CoreHierarchyConfig>();

		for (SectionConfig section : sections.get()) {

			hierarchies.addAll(section.getCoreHierarchies());
		}

		return hierarchies;
	}

	public CoreHierarchyConfig getHierarchy(EntityId rootConceptId) {

		for (CoreHierarchyConfig hierarchy : getHierarchies()) {

			if (hierarchy.getRootConceptId().equals(rootConceptId)) {

				return hierarchy;
			}
		}

		throw new RuntimeException("Hierarchy not found with root concept: " + rootConceptId);
	}

	public ConfigEditActions getEditActions() {

		return editActions;
	}

	public Model createModel() {

		return new Model(this);
	}

	ConfigEditLocation createEditLocation() {

		return new ConfigEditLocation();
	}

	boolean autoGenTargetHierarchy(CoreHierarchyConfig testHierarchy) {

		EntityId rootId = testHierarchy.getRootConceptId();

		for (CoreHierarchyConfig hierarchy : getHierarchies()) {

			for (CoreAttributeConfig attr : hierarchy.getCoreAttributes()) {

				if (attr.autoGenEnabled() && attr.getRootTargetConceptId().equals(rootId)) {

					return true;
				}
			}
		}

		return false;
	}

	private void replaceSingleSection(String newSectionLabel) {

		sections.replace(new SectionConfig(this, newSectionLabel, getHierarchies()));
	}

	private SectionConfig getSingleSectionModeSectionOrNull() {

		if (sections.size() == 1) {

			SectionConfig section = sections.get(0);

			if (section.getLabel().equals(SINGLE_SECTION_MODEL_LABEL)) {

				return section;
			}
		}

		return null;
	}
}
