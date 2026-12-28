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

import java.awt.BorderLayout;
import java.util.*;

import javax.swing.*;
import javax.swing.event.*;

import uk.ac.manchester.cs.mekon_util.gui.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
class AttributesPanel extends ArrayPanel<Attribute> {

	static private final long serialVersionUID = -1;

	static private final String CONSTRAINTS_TITLE = "Constraints";

	private CoreHierarchy coreHierarchy;
	private HierarchyTree coreHierarchyTree;

	private boolean updatingConceptSelection = false;

	private class HierarchyTreeUpdater implements ChangeListener {

		public void stateChanged(ChangeEvent e) {

			if (!updatingConceptSelection) {

				updateTree(getSelectedIndex());
			}
		}

		HierarchyTreeUpdater() {

			addChangeListener(this);

			updateTree(0);
		}

		private void updateTree(int index) {

			if (index != -1) {

				List<Attribute> attributes = coreHierarchy.getAllAttributes();

				if (attributes.size() > index) {

					coreHierarchyTree.setAttributeSelection(attributes.get(index));
				}
			}
		}
	}

	private class ConceptSelectionDrivenRepopulator extends GSelectionListener<GNode> {

		protected void onSelected(GNode node) {

			updatingConceptSelection = true;
			repopulate();
			updatingConceptSelection = false;
		}

		protected void onDeselected(GNode node) {
		}

		ConceptSelectionDrivenRepopulator() {

			coreHierarchyTree.addNodeSelectionListener(this);
		}
	}

	private class ModifierOpsDrivenRepopulator implements HierarchyListener {

		private Modifier modifier;

		public void onModifierAdded(Modifier modifier) {

			repopulate();

			setSelectedIndex(getTabCount() - 1);
		}

		public void onModifierRemoved(Modifier modifier) {

			repopulate();
		}

		ModifierOpsDrivenRepopulator() {

			coreHierarchy.addListener(this);
		}
	}

	private class ModifierLabelUpdater implements EditableIdListener {

		private Modifier modifier;

		public void onIdUpdate() {

			resetTabLabel(modifier);
		}

		ModifierLabelUpdater(Modifier modifier) {

			this.modifier = modifier;

			modifier.addIdListener(this);
		}
	}

	protected List<Attribute> getSources() {

		Concept concept = getSelectedConcept();

		return concept != null
				? concept.getApplicableAttributes()
				: coreHierarchy.getCoreAttributes();
	}

	protected String getTitle(Attribute attribute) {

		return attribute.getLabel();
	}

	protected JComponent createComponent(Attribute attribute) {

		JComponent constComp = createConstraintsComponent(attribute);

		if (attribute.modifierAttribute()) {

			Modifier modifier = (Modifier)attribute;

			JPanel panel = new JPanel(new BorderLayout());

			panel.add(constComp, BorderLayout.CENTER);
			panel.add(new ModifierEditPanel(modifier), BorderLayout.SOUTH);

			new ModifierLabelUpdater(modifier);

			return panel;
		}

		return constComp;
	}

	protected void onRemoved(Attribute attribute) {

		Modifier modifier = (Modifier)attribute;

		modifier.removeIdListenersOfType(ModifierLabelUpdater.class);
	}

	protected boolean requiresItalicizedLabel(Attribute attribute) {

		return attribute.modifierAttribute();
	}

	AttributesPanel(CoreHierarchy coreHierarchy, HierarchyTree coreHierarchyTree) {

		super(JTabbedPane.LEFT);

		this.coreHierarchy = coreHierarchy;
		this.coreHierarchyTree = coreHierarchyTree;

		if (coreHierarchy.potentiallyHasAttributes()) {

			new HierarchyTreeUpdater();

			new ConceptSelectionDrivenRepopulator();
			new ModifierOpsDrivenRepopulator();
		}

		populate();
	}

	private JComponent createConstraintsComponent(Attribute attribute) {

		return TitledPanels.create(createConstraintsPanel(attribute), CONSTRAINTS_TITLE);
	}

	private JComponent createConstraintsPanel(Attribute attribute) {

		return new ConstraintGroupPanel(attribute, coreHierarchyTree, getSelectedConcept());
	}

	private Concept getSelectedConcept() {

		return coreHierarchyTree.getSelectedConcept();
	}
}
