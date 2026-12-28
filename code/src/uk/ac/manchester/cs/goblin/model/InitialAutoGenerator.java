package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
class InitialAutoGenerator {

	private InitialAutoGenResults results = new InitialAutoGenResults();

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

		boolean checkUpdateForAttribute() {

			Concept rootSource = attribute.getRootSourceConcept();
			Concept rootTarget = attribute.getRootTargetConcept();

			updateFromChildren(rootSource, rootTarget);

			removeNonAutoGenConstraints(rootSource);

			if (!rootTarget.getHierarchy().getExtensibility().user()) {

				removeNonAutoGenTargets(rootTarget);
			}

			return updates;
		}

		private void updateFrom(Concept source, Concept target) {

			checkAddConstraints(source, target);
			updateFromChildren(source, target);
		}

		private void updateFromChildren(Concept source, Concept target) {

			for (Concept sourceChild : source.getChildren()) {

				updateFrom(sourceChild, resolveTarget(sourceChild, target));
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

		private Concept resolveTarget(Concept source, Concept targetParent) {

			EntityId id = createTargetId(source);
			Concept target = targetParent.lookForChild(id);

			if (target == null) {

				target = targetParent.addChild(id);

				updates |= true;
			}

			target.setAsAutoGenConcept();

			return target;
		}

		private EntityId createTargetId(Concept source) {

			return attribute.getAutoGenSpec().deriveTargetConceptId(source.getConceptId());
		}
	}

	InitialAutoGenerator(Model model) {

		List<CoreHierarchy> hierarchies = model.getCoreHierarchies();

		while (!hierarchies.isEmpty()) {

			hierarchies = performInitialisationPass(hierarchies);
		}
	}

	InitialAutoGenResults getResults() {

		return results;
	}

	private List<CoreHierarchy> performInitialisationPass(List<CoreHierarchy> hierarchies) {

		List<CoreHierarchy> updatedHierarchies = new ArrayList<CoreHierarchy>();

		for (CoreHierarchy hierarchy : hierarchies) {

			if (checkUpdateHierarchy(hierarchy)) {

				updatedHierarchies.add(hierarchy);
			}
		}

		return updatedHierarchies;
	}

	private boolean checkUpdateHierarchy(CoreHierarchy hierarchy) {

		boolean hierarchyUpdates = false;

		for (Attribute attribute : hierarchy.getCoreAttributes()) {

			if (attribute.autoGenEnabled() && checkUpdateForAttribute(attribute)) {

				results.checkAddUpdateSource(attribute);

				hierarchyUpdates |= true;
			}
		}

		return hierarchyUpdates;
	}

	private boolean checkUpdateForAttribute(Attribute attribute) {

		return new AttributeHandler(attribute).checkUpdateForAttribute();
	}
}
