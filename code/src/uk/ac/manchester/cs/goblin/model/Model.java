package uk.ac.manchester.cs.goblin.model;

import java.net.*;
import java.util.*;

import uk.ac.manchester.cs.goblin.edit.*;

/**
 * @author Colin Puleston
 */
public class Model extends CoreHierarchyContainer {

	private List<Section> sections = new ArrayList<Section>();

	private ModelEditActions editActions = new ModelEditActions();
	private ConceptTracking conceptTracking = new ConceptTracking();
	private ConflictResolver conflictResolver = new ConflictResolver();

	public Model(ModelSpec spec) {

		List<? extends SectionSpec> sectionSpecs = spec.getSections();

		for (SectionSpec sectionSpec : sectionSpecs) {

			sections.add(new Section(this, sectionSpec));
		}

		for (int i = 0 ; i < sections.size() ; i++) {

			sections.get(i).addCoreAttributes(sectionSpecs.get(i));
		}
	}

	public void setConfirmations(Confirmations confirmations) {

		conflictResolver.setConfirmations(confirmations);
	}

	public InitialAutoGenResults initialiseAutoGeneration() {

		InitialAutoGenResults initResults = invokeInitialAutoGenerator();

		for (Hierarchy hierarchy : getCoreHierarchies()) {

			((CoreHierarchy)hierarchy).initialiseAutoGeneration();
		}

		return initResults;
	}

	public Hierarchy createModifierValueHierarchy(EntityId rootConceptId) {

		return new ModifierValueHierarchy(this, rootConceptId);
	}

	public List<Section> getSections() {

		return new ArrayList<Section>(sections);
	}

	public ModelEditActions getEditActions() {

		return editActions;
	}

	ConceptTracking getConceptTracking() {

		return conceptTracking;
	}

	ConflictResolver getConflictResolver() {

		return conflictResolver;
	}

	private InitialAutoGenResults invokeInitialAutoGenerator() {

		return new InitialAutoGenerator(this).getResults();
	}
}
