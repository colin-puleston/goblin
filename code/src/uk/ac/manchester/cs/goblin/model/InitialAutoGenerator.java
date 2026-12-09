package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
class InitialAutoGenerator {

	private boolean anyUpdates = false;
	private boolean passUpdates = false;

	private class AttributeHandler {

		private Attribute attribute;

		private abstract class ConstraintHandler {

			final Concept source;
			final Concept target;

			private boolean preExists = false;

			ConstraintHandler(Concept source, Concept target) {

				this.source = source;
				this.target = target;

				checkExistingConstraints();

				if (!preExists) {

					addTypeConstraint();

					passUpdates |= true;
				}
			}

			abstract void checkExistingConstraints();

			abstract void addTypeConstraint();

			void checkExistingConstraint(Constraint constraint) {

				if (constraint.getTargetValue().equals(target)) {

					preExists |= true;
				}
				else {

					constraint.remove();

					passUpdates |= true;
				}
			}
		}

		private class ValidValuesHandler extends ConstraintHandler {

			ValidValuesHandler(Concept source, Concept target) {

				super(source, target);
			}

			void checkExistingConstraints() {

				Constraint constraint = source.lookForValidValuesConstraint(attribute);

				if (constraint != null) {

					checkExistingConstraint(constraint);
				}
			}

			void addTypeConstraint() {

				source.addValidValuesConstraint(attribute, target);
			}
		}

		private class ImpliedValuesHandler extends ConstraintHandler {

			ImpliedValuesHandler(Concept source, Concept target) {

				super(source, target);
			}

			void checkExistingConstraints() {

				for (Constraint constraint : source.getImpliedValueConstraints(attribute)) {

					checkExistingConstraint(constraint);
				}
			}

			void addTypeConstraint() {

				source.addImpliedValueConstraint(attribute, target);
			}
		}

		AttributeHandler(Attribute attribute) {

			this.attribute = attribute;

			Concept rootSource = attribute.getRootSourceConcept();
			Concept rootTarget = attribute.getRootTargetConcept();

			generateFromChildren(rootSource, rootTarget);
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

				passUpdates |= true;
			}

			child.setAsAutoGenConcept();

			return child;
		}

		private EntityId createTargetConceptId(Concept source) {

			return attribute.getAutoGenSpec().deriveTargetConceptId(source.getConceptId());
		}
	}

	InitialAutoGenerator(Model model) {

		while (true) {

			performPass(model);

			if (!passUpdates) {

				break;
			}

			anyUpdates = true;
			passUpdates = false;
		}
	}

	boolean anyAutoUpdates() {

		return anyUpdates;
	}

	private void performPass(Model model) {

		for (Hierarchy hierarchy : model.getCoreHierarchies()) {

			for (Attribute attribute : hierarchy.getCoreAttributes()) {

				if (attribute.getAutoGenSpec().autoGenEnabled()) {

					new AttributeHandler(attribute);
				}
			}
		}
	}
}
