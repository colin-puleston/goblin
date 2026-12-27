package uk.ac.manchester.cs.goblin.model;

import java.util.*;

import uk.ac.manchester.cs.goblin.edit.*;

/**
 * @author Colin Puleston
 */
public class Modifier extends Attribute {

	private ModifierId modifierId;

	private class ModifierId extends EditableId<EditableIdListener> {

		ModifierId(EntityId id) {

			super(id, getEditActions(), new ArrayList<EditableIdListener>());
		}

		EditLocation createEditLocation() {

			return new ModelEditLocation(Modifier.this);
		}
	}

	private class AddRemoveTarget implements EditTarget {

		public void doAdd() {

			getRootSourceConcept().addModifier(Modifier.this);
		}

		public void doRemove() {

			getRootSourceConcept().removeModifier(Modifier.this);
		}

		public EditLocation createLocation(boolean postRemovalOp) {

			return postRemovalOp
					? new ModelEditLocation(getRootSourceConcept())
					: new ModelEditLocation(Modifier.this);
		}
	}

	public void resetModifierId(EntityId newId) {

		Concept source = getRootSourceConcept();

		if (source.applicableModifier(newId)) {

			throw new RuntimeException("Modifier already exists for concept: " + source);
		}

		modifierId.resetId(newId);
	}

	public void addIdListener(EditableIdListener listener) {

		modifierId.addListener(listener);
	}

	public void removeIdListener(EditableIdListener listener) {

		modifierId.removeListener(listener);
	}

	public void removeIdListenersOfType(Class<? extends EditableIdListener> type) {

		modifierId.removeListenersOfType(type);
	}

	public void remove() {

		performAction(createRemoveAction());
	}

	public boolean modifierAttribute() {

		return true;
	}

	public String getLabel() {

		return modifierId.getId().getLabel();
	}

	public EntityId getModifierId() {

		return modifierId.getId();
	}

	public ConstraintsOption getConstraintsOption() {

		return getRootSourceConcept().getHierarchy().getModifierConstraintsOption();
	}

	public boolean currentlyActive() {

		return getRootSourceConcept().hasModifier(this);
	}

	Modifier(EntityId modifierId, Concept rootSourceConcept, Concept rootTargetConcept) {

		super(rootSourceConcept, rootTargetConcept);

		this.modifierId = new ModifierId(modifierId);
	}

	protected AutoGenSpec getAutoGenSpec() {

		throw new Error("Method should never be invoked!");
	}

	boolean add() {

		performAction(new AddAction(new AddRemoveTarget()));

		return true;
	}

	private EditAction createRemoveAction() {

		EditAction action = new RemoveAction(new AddRemoveTarget());

		List<Constraint> constraints = getConstraintsDownwards();

		constraints.remove(getRootConstraint());

		if (!constraints.isEmpty()) {

			action = incorporateConstraintRemovalEdits(action, constraints);
		}

		return action;
	}

	private EditAction incorporateConstraintRemovalEdits(
							EditAction action,
							List<Constraint> constraints) {

		CompoundEditAction compoundAction = new CompoundEditAction();

		for (Constraint constraint : constraints) {

			compoundAction.addSubAction(constraint.createRemoveAction());
		}

		compoundAction.addSubAction(action);

		return compoundAction;
	}

	private List<Constraint> getConstraintsDownwards() {

		return getRootSourceConcept().getConstraintsDownwards(this);
	}

	private void performAction(EditAction action) {

		getEditActions().perform(action);
	}

	private EditActions<?> getEditActions() {

		return getModel().getEditActions();
	}
}
