package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public interface HierarchyListener {

	public void onModifierAdded(Modifier modifier);

	public void onModifierRemoved(Modifier modifier);
}
