package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
class InitialAutoGenerator {

	private List<Attribute> updateSources = new ArrayList<Attribute>();

	private class AttributeHandler {

		private Attribute attribute;
		private boolean updates = false;

		private Set<Constraint> autoGenConstraints = new HashSet<Constraint>();
		private Set<Concept> autoGenTargets = new HashSet<Concept>();

		private abstract class ConstraintHandler {

			final Concept source;
			final Concept target;

			ConstraintHandler(Concept source, Concept target) {

				this.source = source;
				this.target = target;

				Constraint constraint = lookForExistingConstraint();

				if (constraint == null) {

					constraint = createTypeConstraint();

					constraint.add();

					updates |= true;
				}

				autoGenConstraints.add(constraint);
				autoGenTargets.add(target);
			}

			abstract Constraint lookForExistingConstraint();

			abstract Constraint createTypeConstraint();

			boolean requiredConstraint(Constraint constraint) {

				return constraint.getTargetValue().equals(target);
			}
		}

		private class ValidValuesHandler extends ConstraintHandler {

			ValidValuesHandler(Concept source, Concept target) {

				super(source, target);
			}

			Constraint lookForExistingConstraint() {

				Constraint constraint = source.lookForValidValuesConstraint(attribute);

				return constraint != null && requiredConstraint(constraint)?  constraint : null;
			}

			Constraint createTypeConstraint() {

				return attribute.createValidValues(source, target);
			}
		}

		private class ImpliedValuesHandler extends ConstraintHandler {

			ImpliedValuesHandler(Concept source, Concept target) {

				super(source, target);
			}

			Constraint lookForExistingConstraint() {

				for (Constraint constraint : source.getImpliedValueConstraints(attribute)) {

					if (requiredConstraint(constraint)) {

						return constraint;
					}
				}

				return null;
			}

			Constraint createTypeConstraint() {

				return attribute.createImpliedValue(source, target);
			}
		}

		AttributeHandler(Attribute attribute) {

			this.attribute = attribute;
		}

		boolean checkGenerate() {

			Concept rootSource = attribute.getRootSourceConcept();
			Concept rootTarget = attribute.getRootTargetConcept();

			generateFromChildren(rootSource, rootTarget);

			removeNonAutoGenConstraints(rootSource);

			if (!rootTarget.getHierarchy().getExtensibility().user()) {

				removeNonAutoGenTargets(rootTarget);
			}

			return updates;
		}

		private void generateFrom(Concept source, Concept target) {

			checkAddConstraints(source, target);
			generateFromChildren(source, target);
		}

		private void generateFromChildren(Concept source, Concept target) {

			for (Concept sourceChild : source.getChildren()) {

				generateFrom(sourceChild, resolveTargetChild(sourceChild, target));
			}
		}

		private void removeNonAutoGenConstraints(Concept parent) {

			for (Concept source : parent.getChildren()) {

				for (Constraint constraint : source.getConstraints(attribute)) {

					if (!autoGenConstraints.contains(constraint)) {

						constraint.remove();
					}
				}

				removeNonAutoGenConstraints(source);
			}
		}

		private void removeNonAutoGenTargets(Concept parent) {

			for (Concept target : parent.getChildren()) {

				if (target.getConceptId().dynamicId()
					&& !autoGenTargets.contains(target)) {

					target.remove();
				}
				else {

					removeNonAutoGenTargets(target);
				}
			}
		}

		private void checkAddConstraints(Concept source, Concept target) {

			ConstraintsOption option = attribute.getConstraintsOption();

			if (option.validValues()) {

				new ValidValuesHandler(source, target);
			}

			if (option.impliedValues()) {

				new ImpliedValuesHandler(source, target);
			}
		}

		private Concept resolveTargetChild(Concept sourceChild, Concept target) {

			EntityId id = createTargetConceptId(sourceChild);
			Concept child = target.lookForChild(id);

			if (child == null) {

				child = target.addChild(id);

				updates |= true;
			}

			child.setAsAutoGenConcept();

			return child;
		}

		private EntityId createTargetConceptId(Concept source) {

			return attribute.getAutoGenSpec().deriveTargetConceptId(source.getConceptId());
		}
	}

	InitialAutoGenerator(Model model, Confirmations confirmations) {

		while (performPass(model));

		if (anyAutoUpdates()) {

			confirmations.acknowledgeInitialAutoGenUpdates(updateSources);
		}
	}

	boolean anyAutoUpdates() {

		return !updateSources.isEmpty();
	}

	private boolean performPass(Model model) {

		boolean passUpdates = false;

		for (Hierarchy hierarchy : model.getCoreHierarchies()) {

			passUpdates |= checkGenerateFor(hierarchy);
		}

		return passUpdates;
	}

	private boolean checkGenerateFor(Hierarchy hierarchy) {

		boolean hierarchyUpdates = false;

		for (Attribute attribute : hierarchy.getCoreAttributes()) {

			if (attribute.autoGenEnabled() && checkGenerateFor(attribute)) {

				checkAddUpdateSource(attribute);

				hierarchyUpdates |= true;
			}
		}

		return hierarchyUpdates;
	}

	private boolean checkGenerateFor(Attribute attribute) {

		return new AttributeHandler(attribute).checkGenerate();
	}

	private void checkAddUpdateSource(Attribute attribute) {

		if (!updateSources.contains(attribute)) {

			updateSources.add(attribute);
		}
	}
}
