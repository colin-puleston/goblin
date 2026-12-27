package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public interface HierarchyListener {

	public void onAddedModifier(Modifier modifier);

	public void onRemovedModifier(Modifier modifier);
}
