/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2020 University of Manchester
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package uk.ac.manchester.cs.goblin.gui.model;

import java.util.*;

import uk.ac.manchester.cs.mekon_util.gui.*;

import uk.ac.manchester.cs.goblin.model.*;

/**
 * @author Colin Puleston
 */
class HierarchyTree extends DynamicConceptTree {

	static private final long serialVersionUID = -1;

	private Hierarchy hierarchy;

	private ConceptMover conceptMover = new ConceptMover();

	private ConstraintsDisplayMode constraintsDisplayMode;
	private Attribute attributeSelection = null;

	private class HierarchyConceptNode extends DynamicConceptNode {

		protected void addInitialChildren() {

			super.addInitialChildren();

			addConstraintChildren();
		}

		protected int compareChildrenPriorToLabelCompare(GNode first, GNode second) {

			boolean firstIsConcept = first instanceof ConceptNode;
			boolean secondIsConcept = second instanceof ConceptNode;

			if (firstIsConcept == secondIsConcept) {

				return 0;
			}

			return firstIsConcept ? -1 : 1;
		}

		HierarchyConceptNode(Concept concept) {

			super(concept);
		}

		void onConstraintsUpdated() {

			if (showAnyConstraints()) {

				removeConstraintChildren();
				addConstraintChildren();
			}
		}

		private void removeConstraintChildren() {

			for (GNode child : getChildren()) {

				if (child instanceof ConstraintGroupNode) {

					((ConstraintGroupNode)child).remove();
				}
			}
		}

		private void addConstraintChildren() {

			if (showAnyOutwardConstraints()) {

				addApplicableOutwardConstraintChildren();
			}

			if (showInwardConstraints()) {

				addAllInwardConstraintChildren();
			}
		}

		private void addApplicableOutwardConstraintChildren() {

			for (Attribute attribute : concept.getApplicableAttributes()) {

				if (showOutwardConstraintsFor(attribute)) {

					checkAddConstraintsChild(new OutwardConstraintGroup(concept, attribute));
				}
			}
		}

		private void addAllInwardConstraintChildren() {

			for (Attribute attribute : concept.getApplicableInwardAttributes()) {

				checkAddConstraintsChild(new InwardConstraintGroup(concept, attribute));
			}
		}

		private void checkAddConstraintsChild(ConstraintGroup group) {

			if (group.anyConstraints()) {

				addChild(new ConstraintGroupNode(this, group));
			}
		}
	}

	private abstract class ConstraintsRelatedNode extends ConceptTreeNode {

		final ConceptNode linkedConceptNode;

		ConstraintsRelatedNode(ConceptNode linkedConceptNode) {

			this.linkedConceptNode = linkedConceptNode;
		}

		void selectLinkedConceptNode() {

			linkedConceptNode.select();
		}
	}

	private class ConstraintsRelatedNodeDeselector extends GSelectionListener<GNode> {

		protected void onSelected(GNode node) {

			if (node instanceof ConstraintsRelatedNode) {

				((ConstraintsRelatedNode)node).selectLinkedConceptNode();
			}
		}

		protected void onDeselected(GNode node) {
		}

		ConstraintsRelatedNodeDeselector() {

			addNodeSelectionListener(this);
		}
	}

	private class ConstraintGroupNode extends ConstraintsRelatedNode {

		private ConstraintGroup group;

		protected void addInitialChildren() {

			for (Concept linked : group.getImpliedValueLinkedConcepts()) {

				addChild(new ImpliedValueConstraintLinkedNode(linkedConceptNode, linked));
			}
		}

		protected GCellDisplay getDisplay() {

			return ModelCellDisplay.CONCEPTS_CONSTRAINT_GROUP.forConstraints(group);
		}

		ConstraintGroupNode(ConceptNode linkedConceptNode, ConstraintGroup group) {

			super(linkedConceptNode);

			this.group = group;
		}
	}

	private class ImpliedValueConstraintLinkedNode extends ConstraintsRelatedNode {

		private GCellDisplay display;

		protected GCellDisplay getDisplay() {

			return display;
		}

		ImpliedValueConstraintLinkedNode(ConceptNode linkedConceptNode, Concept linked) {

			super(linkedConceptNode);

			display = ModelCellDisplay.CONCEPTS_CONSTRAINT_IMPLIED_TARGET.forConcept(linked);
		}
	}

	private class ExpandedHierarchyRedisplayer {

		private Concept selectedConcept = getSelectedConceptOrNull();
		private Set<Concept> expandedConcepts = new HashSet<Concept>();

		private abstract class Pass {

			abstract void performPassAction(GNode node, Concept concept);
		}

		private class FindPass extends Pass {

			void performPassAction(GNode node, Concept concept) {

				if (node.expanded()) {

					expandedConcepts.add(concept);
				}
			}
		}

		private class ExpandPass extends Pass {

			void performPassAction(GNode node, Concept concept) {

				if (concept == selectedConcept) {

					node.select();
				}

				if (expandedConcepts.contains(concept)) {

					node.expand();
				}
			}
		}

		ExpandedHierarchyRedisplayer() {

			GNode root = getRootNode();

			performPassActionsFrom(root, new FindPass());
			reinitialise();
			performPassActionsFrom(root, new ExpandPass());
		}

		private void performPassActionsFrom(GNode parent, Pass pass) {

			for (GNode node : parent.getChildren()) {

				if (node instanceof ConceptNode) {

					pass.performPassAction(node, getConcept(node));

					performPassActionsFrom(node, pass);
				}
			}
		}

		private Concept getSelectedConceptOrNull() {

			GNode selNode = getSelectedNode();

			return selNode != null ? getConceptOrNull(selNode) : null;
		}

		private Concept getConcept(GNode node) {

			Concept concept = getConceptOrNull(node);

			if (concept != null) {

				return concept;
			}

			throw new Error("Not a ConceptNode: " + node);
		}

		private Concept getConceptOrNull(GNode node) {

			return ((ConceptTreeNode)node).getConceptOrNull();
		}
	}

	HierarchyTree(Hierarchy hierarchy) {

		super(true);

		this.hierarchy = hierarchy;

		constraintsDisplayMode = ConstraintsDisplayMode.initialModeFor(hierarchy);

		initialise(hierarchy.getRootConcept());

		new ConstraintsRelatedNodeDeselector();
	}

	Hierarchy getHierarchy() {

		return hierarchy;
	}

	ConceptMover getConceptMover() {

		return conceptMover;
	}

	GCellDisplay getConceptDisplay(Concept concept) {

		return getModelCellDisplay(concept).forConcept(concept);
	}

	void setConstraintsDisplayMode(ConstraintsDisplayMode mode) {

		if (mode != constraintsDisplayMode) {

			constraintsDisplayMode = mode;

			redisplayHierarchy();
		}
	}

	void setAttributeSelection(Attribute selection) {

		attributeSelection = selection;

		if (constraintsDisplayMode == ConstraintsDisplayMode.CURRENT_OUTWARDS) {

			redisplayHierarchy();
		}
	}

	void update() {

		reselectSelected();
		updateAllNodeDisplays();
	}

	ConceptNode createConceptNode(Concept concept) {

		return new HierarchyConceptNode(concept);
	}

	ConstraintsDisplayMode getConstraintsDisplayMode() {

		return constraintsDisplayMode;
	}

	ModelCellDisplay getModelCellDisplay(Concept concept) {

		if (concept.coreConcept()) {

			return ModelCellDisplay.CONCEPTS_CORE_CONCEPT;
		}

		if (concept.autoGenTarget()) {

			return ModelCellDisplay.CONCEPTS_AUTO_CONCEPT;
		}

		if (conceptMover.movingConcept(concept)) {

			return ModelCellDisplay.CONCEPTS_USER_CONCEPT_MOVING;
		}

		return ModelCellDisplay.CONCEPTS_USER_CONCEPT_DEFAULT;
	}

	private void redisplayHierarchy() {

		if (getRootNode().expanded()) {

			new ExpandedHierarchyRedisplayer();
		}
		else {

			reinitialise();
		}
	}

	private boolean showAnyConstraints() {

		return showAnyOutwardConstraints() || showInwardConstraints();
	}

	private boolean showAnyOutwardConstraints() {

		return constraintsDisplayMode.anyOutwards();
	}

	private boolean showOutwardConstraintsFor(Attribute attribute) {

		switch (constraintsDisplayMode) {

			case ALL_OUTWARDS:
				return true;

			case CURRENT_OUTWARDS:
				return attribute == attributeSelection;
		}

		throw new Error("Unexpected constraints display-mode: " + constraintsDisplayMode);
	}

	private boolean showInwardConstraints() {

		return constraintsDisplayMode == ConstraintsDisplayMode.ALL_INWARDS;
	}
}