package uk.ac.manchester.cs.goblin.model;

import java.util.*;

import uk.ac.manchester.cs.goblin.edit.*;

/**
 * @author Colin Puleston
 */
class HierarchyAutoGenerator extends HierarchyActionExtender {

	private Set<EntityId> processedTargetIds = new HashSet<EntityId>();

	private class TargetHandler {

		private Concept source;
		private AutoGenSpec autoGenSpec;

		private Concept rootTarget;
		private EntityId targetId;

		TargetHandler(Concept source, Attribute attribute) {

			this.source = source;

			autoGenSpec = attribute.getAutoGenSpec();
			rootTarget = attribute.getRootTargetConcept();

			targetId = toTargetId(source);
		}

		boolean processedTarget() {

			return processedTargetIds.contains(targetId);
		}

		void addProcessedTarget() {

			processedTargetIds.add(targetId);
		}

		Concept getTarget() {

			Concept target = lookForTarget();

			if (target != null) {

				return target;
			}

			throw new RuntimeException(
						"Auto-gen target-concept not found: "
						+ targetId);
		}

		Concept lookForTarget() {

			return rootTarget.getHierarchy().lookForConcept(targetId);
		}

		Concept createTarget() {

			EntityId parentId = toTargetId(source.getParent());

			Concept parent = rootTarget.getHierarchy().getConcept(parentId);
			Concept target = new NonRootDynamicConcept(parent, targetId);

			target.setAsAutoGenConcept();

			return target;
		}

		private EntityId toTargetId(Concept useSource) {

			if (useSource.isRoot()) {

				return rootTarget.getConceptId();
			}

			return autoGenSpec.deriveTargetConceptId(useSource.getConceptId());
		}
	}

	private abstract class ActionModifier {

		final Concept source;
		final CompoundEditAction compoundAction = new CompoundEditAction();

		ActionModifier(Concept source, EditAction baseAction) {

			this.source = source;

			addSubAction(baseAction);
		}

		void addAllAutoGenSubActions() {

			for (Attribute attribute : source.getHierarchy().getAutoGenAttributes()) {

				if (applicableAttribute(attribute)) {

					checkAddAutoGenSubActions(attribute);
				}
			}
		}

		abstract void addAutoGenSubActions(
							Attribute attribute,
							TargetHandler targetHandler);

		void checkAddSubAction(EditAction subAction, TargetHandler targetHandler) {

			if (!targetHandler.processedTarget()) {

				addSubAction(subAction);
			}
		}

		void addSubAction(EditAction subAction) {

			compoundAction.addSubAction(subAction);
		}

		private boolean applicableAttribute(Attribute attribute) {

			Concept attrRootSource = attribute.getRootSourceConcept();

			return attrRootSource.getHierarchy() == source.getHierarchy();
		}

		private void checkAddAutoGenSubActions(Attribute attribute) {

			TargetHandler targetHandler = new TargetHandler(source, attribute);

			addAutoGenSubActions(attribute, targetHandler);

			targetHandler.addProcessedTarget();
		}

		private EntityId toTargetConceptId(Concept source, Attribute attribute) {

			return attribute.getAutoGenSpec().deriveTargetConceptId(source.getConceptId());
		}
	}

	private class AddActionModifier extends ActionModifier {

		AddActionModifier(Concept source, EditAction baseAction) {

			super(source, baseAction);

			addAllAutoGenSubActions();
		}

		void addAutoGenSubActions(Attribute attribute, TargetHandler targetHandler) {

			Concept target = targetHandler.lookForTarget();

			if (target == null) {

				target = targetHandler.createTarget();

				checkAddSubAction(createAddAction(target), targetHandler);
			}

			addConstraintSubActions(attribute, target);
		}

		private void addConstraintSubActions(Attribute attribute, Concept target) {

			ConstraintsOption constraintsOpt = attribute.getConstraintsOption();

			if (constraintsOpt.validValues()) {

				addConstraintSubAction(new ValidValuesConstraint(attribute, source, target));
			}

			if (constraintsOpt.impliedValues()) {

				addConstraintSubAction(new ImpliedValueConstraint(attribute, source, target));
			}
		}

		private void addConstraintSubAction(Constraint constraint) {

			addSubAction(constraint.createAddAction());
		}
	}

	private class RemoveActionModifier extends ActionModifier {

		RemoveActionModifier(Concept source, EditAction baseAction) {

			super(source, baseAction);

			addAllAutoGenSubActions();
		}

		void addAutoGenSubActions(Attribute attribute, TargetHandler targetHandler) {

			checkAddSubAction(createRemoveAction(targetHandler.getTarget()), targetHandler);
		}
	}

	private class MoveActionModifier extends ActionModifier {

		private Concept newSourceParent;

		MoveActionModifier(
			Concept source,
			Concept newSourceParent,
			EditAction baseAction) {

			super(source, baseAction);

			this.newSourceParent = newSourceParent;

			addAllAutoGenSubActions();
		}

		void addAutoGenSubActions(Attribute attribute, TargetHandler targetHandler) {

			Concept target = targetHandler.getTarget();
			Concept newTargetParent = getNewTargetParentConcept(attribute);

			checkAddSubAction(createMoveAction(target, newTargetParent), targetHandler);
		}

		private Concept getNewTargetParentConcept(Attribute attribute) {

			return new TargetHandler(newSourceParent, attribute).getTarget();
		}
	}

	EditAction resolveAddAction(Concept source, EditAction baseAction) {

		return new AddActionModifier(source, baseAction).compoundAction;
	}

	EditAction resolveRemoveAction(Concept source, EditAction baseAction) {

		return new RemoveActionModifier(source, baseAction).compoundAction;
	}

	EditAction resolveMoveAction(
					Concept source,
					Concept newSourceParent,
					EditAction baseAction) {

		return new MoveActionModifier(source, newSourceParent, baseAction).compoundAction;
	}

	private EditAction createAddAction(Concept target) {

		return target.createAddAction(this);
	}

	private EditAction createRemoveAction(Concept target) {

		return target.createRemoveAction(this);
	}

	private EditAction createMoveAction(Concept target, Concept newSourceParent) {

		return target.createMoveAction(newSourceParent, this);
	}
}
