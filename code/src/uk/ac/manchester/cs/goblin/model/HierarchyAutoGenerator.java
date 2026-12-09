package uk.ac.manchester.cs.goblin.model;

import java.util.*;

import uk.ac.manchester.cs.goblin.edit.*;

/**
 * @author Colin Puleston
 */
class HierarchyAutoGenerator {

	static final HierarchyAutoGenerator INERT_GENERATOR = new InertGenerator();

	static private class InertGenerator extends HierarchyAutoGenerator {

		EditAction resolveAddAction(Concept source, EditAction baseAction) {

			return baseAction;
		}

		EditAction resolveRemoveAction(Concept source, EditAction baseAction) {

			return baseAction;
		}

		EditAction resolveMoveAction(
						Concept source,
						Concept newSourceParent,
						EditAction baseAction) {

			return baseAction;
		}
	}

	static HierarchyAutoGenerator getFor(CoreHierarchy hierarchy) {

		HierarchyAutoGenerator gen = new HierarchyAutoGenerator(hierarchy);

		return gen.autoGenAttributes.isEmpty() ? INERT_GENERATOR : gen;
	}

	private List<Attribute> autoGenAttributes = new ArrayList<Attribute>();

	private class TargetConceptRetriever {

		private Concept source;
		private Hierarchy targetHierarchy;
		private AutoGenSpec autoGenSpec;

		TargetConceptRetriever(Concept source, Attribute attribute) {

			this.source = source;

			targetHierarchy = attribute.getRootTargetConcept().getHierarchy();
			autoGenSpec = attribute.getAutoGenSpec();
		}

		Concept getTarget(boolean shouldExist) {

			EntityId id = toTargetId(source);
			Concept target = targetHierarchy.lookForConcept(id);

			if (target == null) {

				return target;
			}

			if (shouldExist) {

				throw new RuntimeException("Auto-gen target-concept not found: " + id);
			}

			return createTarget(id);
		}

		private Concept createTarget(EntityId id) {

			EntityId parentId = toTargetId(source.getParent());

			Concept parent = targetHierarchy.getConcept(parentId);
			Concept target = new NonRootDynamicConcept(parent, id);

			target.setAsAutoGenConcept();

			return target;
		}

		private EntityId toTargetId(Concept useSource) {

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

			for (Attribute attr : autoGenAttributes) {

				addAutoGenSubActions(attr);
			}
		}

		abstract void addAutoGenSubActions(Attribute attribute);

		void addSubAction(EditAction subAction) {

			compoundAction.addSubAction(subAction);
		}

		Concept getTargetConcept(Attribute attribute, boolean shouldExist) {

			return new TargetConceptRetriever(source, attribute).getTarget(shouldExist);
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

		void addAutoGenSubActions(Attribute attribute) {

			Concept target = getTargetConcept(attribute, false);

			addSubAction(target.createAddAction());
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

		void addAutoGenSubActions(Attribute attribute) {

			Concept target = getTargetConcept(attribute, true);

			addSubAction(target.createRemoveAction());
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

		void addAutoGenSubActions(Attribute attribute) {

			Concept target = getTargetConcept(attribute, true);
			Concept newTargetParent = getNewTargetParentConcept(attribute);

			addSubAction(target.createMoveAction(newTargetParent));
		}

		private Concept getNewTargetParentConcept(Attribute attribute) {

			return new TargetConceptRetriever(newSourceParent, attribute).getTarget(true);
		}
	}

	HierarchyAutoGenerator(Hierarchy hierarchy) {

		for (Attribute attribute : hierarchy.getCoreAttributes()) {

			if (attribute.getAutoGenSpec().autoGenEnabled()) {

				autoGenAttributes.add(attribute);
			}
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

	private HierarchyAutoGenerator(CoreHierarchy hierarchy) {

		for (Attribute attribute : hierarchy.getCoreAttributes()) {

			if (attribute.getAutoGenSpec().autoGenEnabled()) {

				autoGenAttributes.add(attribute);
			}
		}
	}

	private HierarchyAutoGenerator() {
	}
}
