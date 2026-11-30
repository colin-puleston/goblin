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

package uk.ac.manchester.cs.goblin.gui.config;

import java.util.*;
import java.awt.BorderLayout;
import java.awt.event.*;
import javax.swing.*;

import uk.ac.manchester.cs.mekon_util.gui.*;

import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
abstract class StringValueInputter extends GDialog {

	static private final long serialVersionUID = -1;

	static private final String CLEAR_BUTTON_LABEL = "Clear";
	static private final String OK_BUTTON_LABEL = "Ok";
	static private final String CANCEL_BUTTON_LABEL = "Cancel";

	static private final int STRUT_SIZE = 10;

	private ClearButton clearButton = new ClearButton();
	private OkButton okButton = new OkButton();

	private List<ValueField> fields = new ArrayList<ValueField>();

	private boolean cancelled = false;

	class ValueField extends GTextField {

		static private final long serialVersionUID = -1;

		private String title;
		private String currentValue = "";

		protected void onCharEntered(char enteredChar) {

			String text = getText();

			if (text.isEmpty() || validValue(text)) {

				currentValue = text;

				updateButtonEnabling();
			}
			else {

				setText(currentValue);
			}
		}

		protected void onTextEntered(String text) {

			dispose();
		}

		ValueField() {

			this(null);
		}

		ValueField(String title) {

			this.title = title;
		}

		JComponent getDisplayComponent() {

			if (title == null) {

				return this;
			}

			return TitledPanels.create(this, title);
		}
	}

	private class ClearButton extends GButton {

		static private final long serialVersionUID = -1;

		protected void doButtonThing() {

			for (ValueField field : fields) {

				field.setText("");
			}

			setEnabled(false);
			okButton.updateEnabling();
		}

		ClearButton() {

			super(CLEAR_BUTTON_LABEL);
		}

		void updateEnabling() {

			setEnabled(anyText());
		}

		private boolean anyText() {

			for (ValueField field : fields) {

				if (!field.getText().isEmpty()) {

					return true;
				}
			}

			return false;
		}
	}

	private class OkButton extends GButton {

		static private final long serialVersionUID = -1;

		protected void doButtonThing() {

			dispose();
		}

		OkButton() {

			super(OK_BUTTON_LABEL);
		}

		void updateEnabling() {

			setEnabled(enableOk());
		}
	}

	private class CancelButton extends GButton {

		static private final long serialVersionUID = -1;

		protected void doButtonThing() {

			cancelled = true;

			dispose();
		}

		CancelButton() {

			super(CANCEL_BUTTON_LABEL);
		}
	}

	private class WindowCloseListener extends WindowAdapter {

		public void windowClosing(WindowEvent e) {

			cancelled = true;
		}
	}

	StringValueInputter(JComponent parent, String title) {

		super(parent, title, true);

		addWindowListener(new WindowCloseListener());
	}

	void addField(ValueField field) {

		fields.add(field);
	}

	void display() {

		updateButtonEnabling();

		display(createMainComponent());
	}

	boolean validValue(String value) {

		return true;
	}

	abstract boolean enableOk();

	boolean cancelled() {

		return cancelled;
	}

	private void updateButtonEnabling() {

		clearButton.updateEnabling();
		okButton.updateEnabling();
	}

	private JComponent createMainComponent() {

		JPanel panel = new JPanel(new BorderLayout());

		panel.add(createValuesComponent(), BorderLayout.CENTER);
		panel.add(createButtonsPanel(), BorderLayout.SOUTH);

		return panel;
	}

	private JComponent createValuesComponent() {

		JPanel panel = new JPanel();
		boolean firstField = true;

		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

		for (ValueField field : fields) {

			panel.add(field.getDisplayComponent());

			if (firstField) {

				firstField = false;
			}
			else {

				panel.add(Box.createVerticalStrut(STRUT_SIZE));
			}
		}

		return panel;
	}

	private JPanel createButtonsPanel() {

		return ControlsPanel.horizontal(clearButton, okButton, new CancelButton());
	}
}


