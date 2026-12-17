package uk.ac.manchester.cs.goblin.model;

import java.util.*;

import uk.ac.manchester.cs.goblin.edit.*;

/**
 * @author Colin Puleston
 */
class HierarchyAutoGenerator extends HierarchyActionExtender {

	private Set<EntityId> processedTargetIds = new HashSet<EntityId>();

	private abstract class ActionModifier {

		final Concept source;
		final CompoundEditAction compoundAction = new CompoundEditAction();

		abstract class AttributeProcessor {

			final Attribute attribute;

			private AutoGenSpec autoGenSpec;
			private Concept rootTarget;
			private EntityId targetId;

			AttributeProcessor(Attribute attribute) {

				this.attribute = attribute;

				autoGenSpec = attribute.getAutoGenSpec();
				rootTarget = attribute.getRootTargetConcept();
				targetId = toTargetId(source);
			}

			void processAttribute() {

				addAutoGenSubActions();

				processedTargetIds.add(targetId);
			}

			abstract void addAutoGenSubActions();

			Concept getTarget() {

				return getTarget(targetId);
			}

			Concept getTarget(Concept forSource) {

				return getTarget(toTargetId(forSource));
			}

			Concept lookForTarget() {

				return lookForTarget(targetId);
			}

			Concept createTarget() {

				EntityId parentId = toTargetId(source.getParent());

				Concept parent = rootTarget.getHierarchy().getConcept(parentId);
				Concept target = new NonRootDynamicConcept(parent, targetId);

				target.setAsAutoGenConcept();

				return target;
			}

			void checkAddTargetSubAction(EditAction subAction) {

				if (!processedTargetIds.contains(targetId)) {

					addSubAction(subAction);
				}
			}

			private EntityId toTargetId(Concept forSource) {

				if (forSource.isRoot()) {

					return rootTarget.getConceptId();
				}

				return autoGenSpec.deriveTargetConceptId(forSource.getConceptId());
			}

			private Concept getTarget(EntityId forTargetId) {

				Concept target = lookForTarget(forTargetId);

				if (target != null) {

					return target;
				}

				throw new RuntimeException(
							"Auto-gen target-concept not found: "
							+ targetId);
			}

			private Concept lookForTarget(EntityId forTargetId) {

				return rootTarget.getHierarchy().lookForConcept(forTargetId);
			}
		}

		ActionModifier(Concept source, EditAction baseAction) {

			this.source = source;

			addSubAction(baseAction);
		}

		void addAllAutoGenSubActions() {

			for (Attribute attribute : source.getHierarchy().getAutoGenAttributes()) {

				if (applicableAttribute(attribute)) {

					createAttributeProcessor(attribute).processAttribute();
				}
			}
		}

		abstract AttributeProcessor createAttributeProcessor(Attribute attribute);

		void addSubAction(EditAction subAction) {

			compoundAction.addSubAction(subAction);
		}

		private boolean applicableAttribute(Attribute attribute) {

			Concept attrRootSource = attribute.getRootSourceConcept();

			return attrRootSource.getHierarchy() == source.getHierarchy();
		}
	}

	private class AddActionModifier extends ActionModifier {

		private class AddActionAttributeProcessor extends AttributeProcessor {

			AddActionAttributeProcessor(Attribute attribute) {

				super(attribute);
			}

			void addAutoGenSubActions() {

				Concept target = lookForTarget();

				if (target == null) {

					target = createTarget();

					checkAddTargetSubAction(createAddAction(target));
				}

				addConstraintSubActions(target);
			}

			private void addConstraintSubActions(Concept target) {

				ConstraintsOption constraintsOpt = attribute.getConstraintsOption();

				if (constraintsOpt.validValues()) {

					addConstraintSubAction(createValidValuesConstraint(target));
				}

				if (constraintsOpt.impliedValues()) {

					addConstraintSubAction(createImpliedValueConstraint(target));
				}
			}

			private ImpliedValueConstraint createImpliedValueConstraint(Concept target) {

				return new ImpliedValueConstraint(attribute, source, target);
			}

			private ValidValuesConstraint createValidValuesConstraint(Concept target) {

				return new ValidValuesConstraint(attribute, source, target);
			}

			private void addConstraintSubAction(Constraint constraint) {

				addSubAction(constraint.createAddAction());
			}
		}

		AddActionModifier(Concept source, EditAction baseAction) {

			super(source, baseAction);

			addAllAutoGenSubActions();
		}

		AttributeProcessor createAttributeProcessor(Attribute attribute) {

			return new AddActionAttributeProcessor(attribute);
		}
	}

	private class RemoveActionModifier extends ActionModifier {

		private class RemoveActionAttributeProcessor extends AttributeProcessor {

			RemoveActionAttributeProcessor(Attribute attribute) {

				super(attribute);
			}

			void addAutoGenSubActions() {

				checkAddTargetSubAction(createRemoveAction(getTarget()));
			}
		}

		RemoveActionModifier(Concept source, EditAction baseAction) {

			super(source, baseAction);

			addAllAutoGenSubActions();
		}

		AttributeProcessor createAttributeProcessor(Attribute attribute) {

			return new RemoveActionAttributeProcessor(attribute);
		}
	}

	private class MoveActionModifier extends ActionModifier {

		private Concept newSourceParent;

		private class MoveActionAttributeProcessor extends AttributeProcessor {

			MoveActionAttributeProcessor(Attribute attribute) {

				super(attribute);
			}

			void addAutoGenSubActions() {

				Concept newTargetParent = getTarget(newSourceParent);

				checkAddTargetSubAction(createMoveAction(getTarget(), newTargetParent));
			}
		}

		MoveActionModifier(
			Concept source,
			Concept newSourceParent,
			EditAction baseAction) {

			super(source, baseAction);

			this.newSourceParent = newSourceParent;

			addAllAutoGenSubActions();
		}

		AttributeProcessor createAttributeProcessor(Attribute attribute) {

			return new MoveActionAttributeProcessor(attribute);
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
