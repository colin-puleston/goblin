package uk.ac.manchester.cs.goblin.model;

import java.util.*;

import uk.ac.manchester.cs.goblin.edit.*;

/**
 * @author Colin Puleston
 */
public abstract class Concept {

	static public boolean allSubsumed(
							Collection<Concept> testSubsumers,
							Collection<Concept> testSubsumeds) {

		for (Concept testSubsumed : testSubsumeds) {

			if (!testSubsumed.subsumedByAny(testSubsumers)) {

				return false;
			}
		}

		return true;
	}

	private Hierarchy hierarchy;

	private ConceptId conceptId;

	private ConceptTracker parent;
	private ConceptTrackerSet children = new ConceptTrackerSet();

	private AttributeTrackerSet dynamicAttributes = new AttributeTrackerSet();
	private AttributeTrackerSet inwardDynamicAttributes = new AttributeTrackerSet();

	private ConstraintTrackerSet constraints = new ConstraintTrackerSet();
	private ConstraintTrackerSet inwardConstraints = new ConstraintTrackerSet();

	private List<ConceptListener> listeners = new ArrayList<ConceptListener>();

	private class ConceptId extends EditableId<ConceptListener> {

		ConceptId(EntityId id) {

			super(id, getEditActions(), listeners);
		}

		EditLocation createEditLocation() {

			return new ModelEditLocation(Concept.this);
		}
	}

	private class AddRemoveTarget implements EditTarget {

		public void doAdd() {

			Concept.this.doAdd();
		}

		public void doRemove() {

			Concept.this.doRemove();
		}

		public EditLocation createLocation(boolean postRemovalOp) {

			return postRemovalOp
					? new ModelEditLocation(hierarchy)
					: new ModelEditLocation(Concept.this);
		}

		Concept getConcept() {

			return Concept.this;
		}
	}

	private class ReplaceConceptAction extends ReplaceAction<AddRemoveTarget> {

		protected void performInterSubActionUpdates(
								AddRemoveTarget target1,
								AddRemoveTarget target2) {

			getConceptTracking().updateForReplacement(target1.getConcept(), target2.getConcept());
		}

		ReplaceConceptAction(Concept replacement) {

			super(new AddRemoveTarget(), replacement.createAddRemoveTarget());
		}
	}

	private class ConstraintMatcher {

		private Attribute attribute;
		private boolean inwards;

		private ConstraintSemantics semantics = null;
		private List<Concept> targetValues = null;

		ConstraintMatcher(Attribute attribute, boolean inwards) {

			this.attribute = attribute;
			this.inwards = inwards;
		}

		void setMatchSemantics(ConstraintSemantics semantics) {

			this.semantics = semantics;
		}

		void setMatchTargetValues(Collection<Concept> targetValues) {

			this.targetValues = new ArrayList<Concept>(targetValues);
		}

		boolean anyMatches() {

			return !findMatches(true).isEmpty();
		}

		List<Constraint> getAll() {

			return findMatches(false);
		}

		Constraint getOneOrZero() {

			List<Constraint> matches = findMatches(true);

			return matches.isEmpty() ? null : matches.iterator().next();
		}

		private List<Constraint> findMatches(boolean maxOne) {

			List<Constraint> selections = new ArrayList<Constraint>();

			for (Constraint candidate : getCandidates()) {

				if (match(candidate)) {

					selections.add(candidate);

					if (maxOne) {

						break;
					}
				}
			}

			return selections;
		}

		private List<Constraint> getCandidates() {

			return (inwards ? inwardConstraints : constraints).getEntities();
		}

		private boolean match(Constraint candidate) {

			return candidate.onAttribute(attribute)
					&& checkSemanticsMatch(candidate)
					&& checkTargetValuesMatch(candidate);
		}

		private boolean checkSemanticsMatch(Constraint candidate) {

			return semantics == null || candidate.hasSemantics(semantics);
		}

		private boolean checkTargetValuesMatch(Constraint candidate) {

			return targetValues == null || candidate.getTargetValues().equals(targetValues);
		}
	}

	public boolean resetConceptId(EntityId newId) {

		checkCanPerformOperation(canResetId());

		EntityId currentId = getConceptId();

		if (currentId.equals(newId)) {

			if (!newId.getLabel().equals(currentId.getLabel())) {

				conceptId.resetId(newId);
			}
		}
		else {

			if (getModel().containsConcept(newId)) {

				return false;
			}

			conceptId.resetId(newId);
		}

		return true;
	}

	public void addListener(ConceptListener listener) {

		listeners.add(listener);
	}

	public void removeListener(ConceptListener listener) {

		listeners.remove(listener);
	}

	public boolean move(Concept newParent) {

		checkCanPerformOperation(canMove());

		EditAction action = checkCreateMoveAction(newParent);

		if (action != null) {

			performAction(action);

			return true;
		}

		return false;
	}

	public void remove() {

		checkCanPerformOperation(canMove());

		performAction(createRemoveAction());
	}

	public Concept addChild(EntityId id) {

		Concept child = createChild(id);

		child.parent = toTracker();
		child.perfomAddAction();

		return child;
	}

	public DynamicAttribute addDynamicAttribute(EntityId attrId, EntityId rootTargetConceptId) {

		Hierarchy targets = getModel().createDynamicValueHierarchy(rootTargetConceptId);

		return addDynamicAttribute(attrId, targets.getRootConcept());
	}

	public DynamicAttribute addDynamicAttribute(EntityId attrId, Concept rootTargetConcept) {

		if (applicableDynamicAttribute(attrId)) {

			throw new RuntimeException("Dynamic attribute already exists: " + attrId);
		}

		DynamicAttribute attribute = new DynamicAttribute(attrId, this, rootTargetConcept);

		if (attribute.add()) {

			return attribute;
		}

		return null;
	}

	public boolean addValidValuesConstraint(Attribute attribute, Concept targetValue) {

		return addValidValuesConstraint(attribute, Collections.singletonList(targetValue));
	}

	public boolean addValidValuesConstraint(Attribute attribute, Collection<Concept> targetValues) {

		if (constraintExists(attribute, ConstraintSemantics.VALID_VALUES, targetValues)) {

			return false;
		}

		return attribute.createValidValues(this, targetValues).add();
	}

	public boolean addImpliedValueConstraint(Attribute attribute, Concept targetValue) {

		if (constraintExists(attribute, ConstraintSemantics.IMPLIED_VALUE, targetValue)) {

			return false;
		}

		return attribute.createImpliedValue(this, targetValue).add();
	}

	public String toString() {

		return conceptId.getId().toString();
	}

	public Model getModel() {

		return hierarchy.getModel();
	}

	public Hierarchy getHierarchy() {

		return hierarchy;
	}

	public EntityId getConceptId() {

		return conceptId.getId();
	}

	public boolean isRoot() {

		return parent == null;
	}

	public boolean isLeaf() {

		return children.isEmpty();
	}

	public abstract boolean coreConcept();

	public boolean autoGenSource() {

		return hierarchy.autoGenSource();
	}

	public abstract boolean autoGenTarget();

	public abstract boolean canResetId();

	public abstract boolean canMove();

	public Concept getParent() {

		if (parent == null) {

			throw new RuntimeException("Cannot perform operation on root concept!");
		}

		return parent.getEntity();
	}

	public List<Concept> getParents() {

		return Collections.singletonList(getParent());
	}

	public List<Concept> getChildren() {

		return children.getEntities();
	}

	public Concept lookForChild(EntityId id) {

		for (Concept child : children.getEntities()) {

			if (child.getConceptId().equals(id)) {

				return child;
			}
		}

		return null;
	}

	public boolean subsumedBy(Concept testSubsumer) {

		return equals(testSubsumer) || descendantOf(testSubsumer);
	}

	public boolean subsumedByAny(Collection<Concept> testSubsumers) {

		for (Concept testSubsumer : testSubsumers) {

			if (subsumedBy(testSubsumer)) {

				return true;
			}
		}

		return false;
	}

	public boolean descendantOf(Concept testAncestor) {

		return getParent().equals(testAncestor) || getParent().descendantOf(testAncestor);
	}

	public List<Attribute> getApplicableAttributes() {

		List<Attribute> attributes = new ArrayList<Attribute>();

		attributes.addAll(hierarchy.getCoreAttributes());
		attributes.addAll(getDynamicAttributesUpwards());

		return attributes;
	}

	public List<Attribute> getApplicableInwardAttributes() {

		List<Attribute> attributes = new ArrayList<Attribute>();

		attributes.addAll(hierarchy.getInwardCoreAttributes());
		attributes.addAll(getInwardDynamicAttributesUpwards());

		return attributes;
	}

	public boolean applicableDynamicAttribute(EntityId attrId) {

		for (DynamicAttribute attribute : dynamicAttributes.getDynamicAttributes()) {

			if (attribute.getAttributeId().equals(attrId)) {

				return true;
			}
		}

		if (isRoot()) {

			return false;
		}

		return getParent().applicableDynamicAttribute(attrId);
	}

	public List<Constraint> getConstraints() {

		return constraints.getEntities();
	}

	public List<Constraint> getConstraints(Attribute attribute) {

		return new ConstraintMatcher(attribute, false).getAll();
	}

	public Constraint lookForConstraint(Attribute attribute, ConstraintSemantics semantics) {

		ConstraintMatcher matcher = new ConstraintMatcher(attribute, false);

		matcher.setMatchSemantics(semantics);

		return matcher.getOneOrZero();
	}

	public Constraint lookForValidValuesConstraint(Attribute attribute) {

		return lookForConstraint(attribute, ConstraintSemantics.VALID_VALUES);
	}

	public Constraint lookForImpliedValueConstraint(Attribute attribute) {

		return lookForConstraint(attribute, ConstraintSemantics.IMPLIED_VALUE);
	}

	public List<Constraint> getImpliedValueConstraints(Attribute attribute) {

		ConstraintMatcher matcher = new ConstraintMatcher(attribute, false);

		matcher.setMatchSemantics(ConstraintSemantics.IMPLIED_VALUE);

		return matcher.getAll();
	}

	public Constraint getClosestValidValuesConstraint(Attribute attribute) {

		Constraint sub = lookForValidValuesConstraint(attribute);

		return sub != null ? sub : getClosestAncestorValidValuesConstraint(attribute);
	}

	public Constraint getClosestAncestorValidValuesConstraint(Attribute attribute) {

		return getParent().getClosestValidValuesConstraint(attribute);
	}

	public List<Constraint> getInwardConstraints() {

		return inwardConstraints.getEntities();
	}

	public List<Constraint> getInwardConstraints(Attribute attribute) {

		return new ConstraintMatcher(attribute, true).getAll();
	}

	Concept(Hierarchy hierarchy, EntityId conceptId) {

		this.hierarchy = hierarchy;
		this.conceptId = new ConceptId(conceptId);
	}

	Concept(Concept parent, EntityId conceptId) {

		this(parent.getHierarchy(), conceptId);

		this.parent = parent.toTracker();
	}

	Concept(Concept replaced, Concept newParent) {

		hierarchy = replaced.hierarchy;
		conceptId = new ConceptId(replaced.getConceptId());
		children = replaced.children.copy();
		constraints = replaced.constraints.copy();
		inwardConstraints = replaced.inwardConstraints.copy();

		parent = newParent.toTracker();
	}

	void setAsAutoGenConcept() {

		createInvalidOperationException();
	}

	EditAction createAddAction() {

		return createAddAction(initialiseActionExtender());
	}

	EditAction createAddAction(HierarchyActionExtender actionExtender) {

		EditAction action = new AddAction(new AddRemoveTarget());

		return actionExtender.resolveAddAction(this, action);
	}

	EditAction createRemoveAction() {

		return createRemoveAction(initialiseActionExtender());
	}

	EditAction createRemoveAction(HierarchyActionExtender actionExtender) {

		EditAction action = new RemoveAction(new AddRemoveTarget());

		if (!inwardConstraints.isEmpty()) {

			action = incorporateInwardTargetRemovalEdits(action);
		}

		return actionExtender.resolveRemoveAction(this, action);
	}

	EditAction createMoveAction(Concept newParent) {

		return createMoveAction(newParent, initialiseActionExtender());
	}

	EditAction createMoveAction(Concept newParent, HierarchyActionExtender actionExtender) {

		Concept replacement = createMovedReplacement(newParent);
		EditAction action = new ReplaceConceptAction(replacement);

		return actionExtender.resolveMoveAction(this, newParent, action);
	}

	EditAction checkCreateMoveAction(Concept newParent) {

		ConflictResolution conflictRes = checkMoveConflicts(newParent);

		if (conflictRes.resolvable()) {

			EditAction action = createMoveAction(newParent);

			return conflictRes.incorporateResolvingEdits(action);
		}

		return null;
	}

	void addDynamicAttribute(DynamicAttribute attribute) {

		Concept rootTarget = attribute.getRootTargetConcept();
		Constraint rootConstraint = attribute.getRootConstraint() ;

		dynamicAttributes.add(attribute);
		rootTarget.inwardDynamicAttributes.add(attribute);

		addConstraintNoListenerPoll(rootConstraint);

		hierarchy.onAddedDynamicAttribute(attribute);
		onOutwardConstraintAdded(rootConstraint);
	}

	void removeDynamicAttribute(DynamicAttribute attribute) {

		Concept rootTarget = attribute.getRootTargetConcept();
		Constraint rootConstraint = attribute.getRootConstraint() ;

		dynamicAttributes.remove(attribute);
		rootTarget.inwardDynamicAttributes.remove(attribute);

		removeConstraintNoListenerPoll(rootConstraint);

		hierarchy.onRemovedDynamicAttribute(attribute);
		onOutwardConstraintRemoved(rootConstraint);
	}

	void addConstraint(Constraint constraint) {

		addConstraintNoListenerPoll(constraint);
		onOutwardConstraintAdded(constraint);
	}

	void removeConstraint(Constraint constraint) {

		removeConstraintNoListenerPoll(constraint);
		onOutwardConstraintRemoved(constraint);
	}

	ConceptTracker toTracker() {

		return getConceptTracking().toTracker(this);
	}

	Concept lookForConceptDownwards(EntityId id) {

		if (getConceptId().equals(id)) {

			return this;
		}

		for (Concept child : getChildren()) {

			Concept concept = child.lookForConceptDownwards(id);

			if (concept != null) {

				return concept;
			}
		}

		return null;
	}

	boolean hasDynamicAttribute(DynamicAttribute attribute) {

		return dynamicAttributes.containsEntity(attribute);
	}

	List<DynamicAttribute> getDynamicAttributesUpwards() {

		List<DynamicAttribute> attributes = new ArrayList<DynamicAttribute>();

		collectDynamicAttributesUpwards(attributes);

		return attributes;
	}

	List<DynamicAttribute> getDynamicAttributesDownwards() {

		List<DynamicAttribute> attributes = new ArrayList<DynamicAttribute>();

		collectDynamicAttributesDownwards(attributes);

		return attributes;
	}

	List<Constraint> getConstraintsDownwards(Attribute attribute) {

		List<Constraint> constraints = new ArrayList<Constraint>();

		collectConstraintsDownwards(attribute, constraints);

		return constraints;
	}

	abstract Concept createMovedReplacement(Concept newParent);

	RuntimeException createInvalidOperationException() {

		return new RuntimeException("Cannot perform operation on this concept!");
	}

	private void perfomAddAction() {

		performAction(createAddAction());
	}

	private void doAdd() {

		Concept parent = getParent();

		parent.children.add(this);
		parent.onChildAdded(this);
	}

	private void doRemove() {

		getParent().children.remove(this);

		onConceptRemoved();

		removeAllConceptListenersDownwards();
	}

	private Concept createChild(EntityId id) {

		if (id.dynamicId()) {

			if (hierarchy.getExtensibility().none()) {

				throw createInvalidOperationException();
			}

			return new NonRootDynamicConcept(hierarchy, id);
		}

		return new NonRootCoreConcept(hierarchy, id);
	}

	private void addConstraintNoListenerPoll(Constraint constraint) {

		ConstraintTracker tracker = constraints.add(constraint);

		for (Concept target : constraint.getTargetValues()) {

			target.inwardConstraints.add(tracker);
		}
	}

	private void removeConstraintNoListenerPoll(Constraint constraint) {

		ConstraintTracker tracker = constraints.remove(constraint);

		for (Concept target : constraint.getTargetValues()) {

			target.inwardConstraints.remove(tracker);
		}
	}

	private void onOutwardConstraintAdded(Constraint constraint) {

		onConstraintAdded(constraint, true);

		for (Concept target : constraint.getTargetValues()) {

			target.onConstraintAdded(constraint, false);
		}
	}

	private void onOutwardConstraintRemoved(Constraint constraint) {

		onConstraintRemoved(constraint, true);

		for (Concept target : constraint.getTargetValues()) {

			target.onConstraintRemoved(constraint, false);
		}
	}

	private EditAction incorporateInwardTargetRemovalEdits(EditAction action) {

		CompoundEditAction compoundAction = new CompoundEditAction();

		addInwardTargetRemovalEditsDownwards(compoundAction);

		compoundAction.addSubAction(action);

		return compoundAction;
	}

	private void addInwardTargetRemovalEditsDownwards(CompoundEditAction compoundAction) {

		for (Constraint constraint : inwardConstraints.getEntities()) {

			compoundAction.addSubAction(constraint.createTargetValueRemovalEditAction(this));
		}

		for (Concept child : getChildren()) {

			child.addInwardTargetRemovalEditsDownwards(compoundAction);
		}
	}

	private void removeAllConceptListenersDownwards() {

		listeners.clear();

		for (Concept child : getChildren()) {

			child.removeAllConceptListenersDownwards();
		}
	}

	private ConflictResolution checkMoveConflicts(Concept newParent) {

		return getModel().getConflictResolver().checkConceptMove(this, newParent);
	}

	private List<DynamicAttribute> getInwardDynamicAttributesUpwards() {

		List<DynamicAttribute> attributes = new ArrayList<DynamicAttribute>();

		collectInwardDynamicAttributesUpwards(attributes);

		return attributes;
	}

	private void collectDynamicAttributesUpwards(List<DynamicAttribute> attributes) {

		if (!isRoot()) {

			getParent().collectDynamicAttributesUpwards(attributes);
		}

		attributes.addAll(dynamicAttributes.getDynamicAttributes());
	}

	private void collectInwardDynamicAttributesUpwards(List<DynamicAttribute> attributes) {

		if (!isRoot()) {

			getParent().collectInwardDynamicAttributesUpwards(attributes);
		}

		attributes.addAll(inwardDynamicAttributes.getDynamicAttributes());
	}

	private void collectDynamicAttributesDownwards(List<DynamicAttribute> attributes) {

		attributes.addAll(dynamicAttributes.getDynamicAttributes());

		for (Concept child : getChildren()) {

			child.collectDynamicAttributesDownwards(attributes);
		}
	}

	private void collectConstraintsDownwards(
					Attribute attribute,
					List<Constraint> constraints) {

		constraints.addAll(getConstraints(attribute));

		for (Concept child : getChildren()) {

			child.collectConstraintsDownwards(attribute, constraints);
		}
	}

	private boolean constraintExists(
						Attribute attribute,
						ConstraintSemantics semantics,
						Concept targetValue) {

		return constraintExists(attribute, semantics, Collections.singleton(targetValue));
	}

	private boolean constraintExists(
						Attribute attribute,
						ConstraintSemantics semantics,
						Collection<Concept> targetValues) {

		ConstraintMatcher matcher = new ConstraintMatcher(attribute, false);

		matcher.setMatchSemantics(semantics);
		matcher.setMatchTargetValues(targetValues);

		return matcher.anyMatches();
	}

	private void onChildAdded(Concept child) {

		for (ConceptListener listener : copyListeners()) {

			listener.onChildAdded(child);
		}
	}

	private void onConstraintAdded(Constraint constraint, boolean outward) {

		for (ConceptListener listener : copyListeners()) {

			listener.onConstraintAdded(constraint, outward);
		}
	}

	private void onConstraintRemoved(Constraint constraint, boolean outward) {

		for (ConceptListener listener : copyListeners()) {

			listener.onConstraintRemoved(constraint, outward);
		}
	}

	private void onConceptRemoved() {

		for (ConceptListener listener : copyListeners()) {

			listener.onConceptRemoved();
		}
	}

	private List<ConceptListener> copyListeners() {

		return new ArrayList<ConceptListener>(listeners);
	}

	private void checkCanPerformOperation(boolean canDo) {

		if (!canDo) {

			throw createInvalidOperationException();
		}
	}

	private AddRemoveTarget createAddRemoveTarget() {

		return new AddRemoveTarget();
	}

	private void performAction(EditAction action) {

		getEditActions().perform(action);
	}

	private EditActions<?> getEditActions() {

		return getModel().getEditActions();
	}

	private ConceptTracking getConceptTracking() {

		return getModel().getConceptTracking();
	}

	private HierarchyActionExtender initialiseActionExtender() {

		return hierarchy.initialiseActionExtender();
	}
}
