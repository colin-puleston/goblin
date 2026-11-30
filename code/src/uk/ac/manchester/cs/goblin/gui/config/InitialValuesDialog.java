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

import java.awt.Dimension;
import javax.swing.*;

/**
 * @author Colin Puleston
 */
class InitialValuesDialog extends ValueSetsDialog {

	static private final long serialVersionUID = -1;

	static private final String TITLE_FORMAT = "Create %s configuration";

	static private final Dimension WINDOW_SIZE = new Dimension(500, 600);

	private ValuesPanel valuesPanel;

	InitialValuesDialog(ValuesPanel valuesPanel, String editedEntity) {

		super(String.format(TITLE_FORMAT, editedEntity));

		this.valuesPanel = valuesPanel;

		setPreferredSize(WINDOW_SIZE);

		displayValueSets(new JScrollPane(valuesPanel));
	}

	ValuesPanel[] getValuesPanels() {

		return new ValuesPanel[]{valuesPanel};
	}

	boolean allRequiredValuesPresent(ValuesPanel valuesPanel) {

		return valuesPanel.allValuesPresent();
	}
}
