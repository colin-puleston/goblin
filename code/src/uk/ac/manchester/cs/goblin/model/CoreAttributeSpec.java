package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public interface CoreAttributeSpec {

	public String getLabel();

	public CoreHierarchySpec getSourceHierarchy();

	public EntityId getRootSourceConceptId();

	public EntityId getRootTargetConceptId();

	public ConstraintsOption getConstraintsOption();

	public AutoGenSpec getAutoGenSpec();

	public CoreAttribute createAttribute(Model model);
}
