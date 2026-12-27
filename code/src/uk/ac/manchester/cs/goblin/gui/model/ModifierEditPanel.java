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

import java.awt.*;
import javax.swing.*;

import uk.ac.manchester.cs.mekon_util.gui.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
class ModifierEditPanel extends JPanel {

	static private final long serialVersionUID = -1;

	static private final String TITLE = "Edit modifier";

	static private final String RESET_ID_LABEL = "Id...";
	static private final String VALUES_LABEL = "Values...";
	static private final String REMOVE_LABEL = "Del";

	private Modifier modifier;

	private class ResetIdButton extends GButton {

		static private final long serialVersionUID = -1;

		protected void doButtonThing() {

			checkResetModifierId();
		}

		ResetIdButton() {

			super(RESET_ID_LABEL);
		}
	}

	private class ValuesButton extends GButton {

		static private final long serialVersionUID = -1;

		protected void doButtonThing() {

			new ModifierValuesEditDialog(modifier);
		}

		ValuesButton() {

			super(VALUES_LABEL);
		}
	}

	private class RemoveButton extends GButton {

		static private final long serialVersionUID = -1;

		protected void doButtonThing() {

			checkRemoveModifier();
		}

		RemoveButton() {

			super(REMOVE_LABEL);
		}
	}

	ModifierEditPanel(Modifier modifier) {

		super(new BorderLayout());

		this.modifier = modifier;

		TitledPanels.setTitle(this, TITLE);

		add(createEditButtonsPanel(), BorderLayout.WEST);
		add(new RemoveButton(), BorderLayout.EAST);
	}

	private JPanel createEditButtonsPanel() {

		return ControlsPanel.horizontal(new ResetIdButton(), new ValuesButton());
	}

	private boolean checkResetModifierId() {

		EntityId newId = checkObtainModifierId();

		if (newId != null) {

			Concept source = modifier.getRootSourceConcept();

			if (source.applicableModifier(newId)) {

				showModifierAlreadyExistsMessage(source);
			}
			else {

				modifier.resetModifierId(newId);
			}
		}

		return false;
	}

	private void checkRemoveModifier() {

		if (obtainModifierRemovalConfirmation()) {

			modifier.remove();
		}
	}

	private EntityId checkObtainModifierId() {

		return new ModifierIdInputter(this, modifier.getModifierId()).getInputOrNull();
	}

	private void showModifierAlreadyExistsMessage(Concept source) {

		String sourceName = source.getConceptId().getName();

		InfoDisplay.inform("Modifier already exists for concept: " + sourceName);
	}

	private boolean obtainModifierRemovalConfirmation() {

		return InfoDisplay.checkContinue(createRemovalConfirmationMessage());
	}

	private String createRemovalConfirmationMessage() {

		StringBuilder msg = new StringBuilder();

		msg.append("Removing modifier: " + modifier.getModifierId().getLabel());
		msg.append(" plus any associated constraints");

		return msg.toString();
	}
}
