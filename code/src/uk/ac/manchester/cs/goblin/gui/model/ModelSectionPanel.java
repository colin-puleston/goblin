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

import javax.swing.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
class ModelSectionPanel extends ArrayPanel<CoreHierarchy> {

	static private final long serialVersionUID = -1;

	private ModelSection section;

	private List<CoreHierarchyPanel> coreHierarchyPanels = new ArrayList<CoreHierarchyPanel>();

	private class LocationDisplay {

		private CoreHierarchy displayHierarchy;
		private Concept displayConcept;
		private Attribute displayAttribute;

		LocationDisplay(CoreHierarchy coreHierarchy, ModelEditLocation location) {

			displayHierarchy = coreHierarchy;
			displayConcept = location.getEditedConceptOrNull();
			displayAttribute = location.getEditedAttributeOrNull();
		}

		LocationDisplay(CoreHierarchy coreHierarchy, Modifier modifier) {

			displayHierarchy = coreHierarchy;
			displayConcept = modifier.getRootSourceConcept();
			displayAttribute = modifier;
		}

		void displayLocation() {

			makeSourceVisible(displayHierarchy);

			CoreHierarchyPanel hierarchyPanel = getCoreHierarchyPanel();

			if (displayConcept != null) {

				hierarchyPanel.selectConcept(displayConcept);

				if (displayAttribute != null) {

					hierarchyPanel.selectAttribute(displayAttribute);
				}
			}
		}

		private CoreHierarchyPanel getCoreHierarchyPanel() {

			return coreHierarchyPanels.get(getSources().indexOf(displayHierarchy));
		}
	}

	protected List<CoreHierarchy> getSources() {

		return section.getCoreHierarchies();
	}

	protected String getTitle(CoreHierarchy hierarchy) {

		String title = hierarchy.getLabel();
		String suffix = getTitleSuffix(hierarchy);

		if (!suffix.isEmpty()) {

			title += (" " + suffix);
		}

		return title;
	}

	protected JComponent createComponent(CoreHierarchy hierarchy) {

		CoreHierarchyPanel panel = new CoreHierarchyPanel(hierarchy);

		coreHierarchyPanels.add(panel);

		return panel;
	}

	ModelSectionPanel(ModelSection section) {

		super(JTabbedPane.LEFT);

		this.section = section;

		populate();
	}

	String getTitle() {

		return section.getLabel();
	}

	boolean checkMakeEditVisible(ModelEditLocation location) {

		LocationDisplay locationDisplay = toLocationDisplayOrNull(location);

		if (locationDisplay != null) {

			locationDisplay.displayLocation();

			return true;
		}

		return false;
	}

	private LocationDisplay toLocationDisplayOrNull(ModelEditLocation location) {

		Hierarchy edHierarchy = location.getEditedHierarchy();

		for (CoreHierarchy coreHierarchy : section.getCoreHierarchies()) {

			if (coreHierarchy.equals(edHierarchy)) {

				return new LocationDisplay(coreHierarchy, location);
			}

			for (Modifier modifier : coreHierarchy.getModifiers()) {

				Hierarchy valuesHierarchy = modifier.getRootTargetConcept().getHierarchy();

				if (valuesHierarchy.equals(edHierarchy)) {

					return new LocationDisplay(coreHierarchy, modifier);
				}
			}
		}

		return null;
	}

	private String getTitleSuffix(CoreHierarchy hierarchy) {

		String suffix = "";

		if (hierarchy.potentiallyHasInwardAttributes()) {

			suffix += "<=";

			if (hierarchy.potentiallyHasAttributes()) {

				suffix += ">";
			}
		}
		else {

			if (hierarchy.potentiallyHasAttributes()) {

				suffix += "=>";
			}
		}

		return suffix;
	}
}
