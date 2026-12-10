package uk.ac.manchester.cs.goblin.edit;

import java.util.*;

/**
 * @author Colin Puleston
 */
public class CompoundEditAction extends EditAction {

	private LinkedList<EditAction> subActions = new LinkedList<EditAction>();

	public CompoundEditAction(EditAction... subActions) {

		this(Arrays.asList(subActions));
	}

	public CompoundEditAction(Collection<EditAction> subActions) {

		this.subActions.addAll(subActions);
	}

	public void addSubAction(EditAction subAction) {

		subActions.add(subAction);
	}

	public void addSubActions(List<EditAction> subActions) {

		this.subActions.addAll(subActions);
	}

	public int subActionCount() {

		return subActions.size();
	}

	void perform(boolean forward) {

		Iterator<EditAction> i = directionIterator(forward);

		while (i.hasNext()) {

			i.next().perform(forward);
		}
	}

	AtomicEditAction<?> getFinalAtomicAction(boolean forward) {

		EditAction finalSub = directionIterator(!forward).next();

		if (finalSub instanceof AtomicEditAction) {

			return (AtomicEditAction<?>)finalSub;
		}

		return finalSub.getFinalAtomicAction(forward);
	}

	private Iterator<EditAction> directionIterator(boolean forward) {

		return forward ? subActions.iterator() : subActions.descendingIterator();
	}
}
