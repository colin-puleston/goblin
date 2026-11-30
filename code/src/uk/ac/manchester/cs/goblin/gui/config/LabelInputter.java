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

import java.awt.*;
import javax.swing.*;

/**
 * @author Colin Puleston
 */
class LabelInputter extends StringValueInputter {

	static private final long serialVersionUID = -1;

	static private final String TITLE_FORMAT = "Enter %s label";

	static private final Dimension WINDOW_SIZE = new Dimension(300, 120);

	private ValueField valueField = new ValueField();

	LabelInputter(JComponent parent, String stringRole) {

		super(parent, String.format(TITLE_FORMAT, stringRole));

		setPreferredSize(WINDOW_SIZE);

		addField(valueField);
		display();
	}

	String getInputOrNull() {

		if (!cancelled()) {

			String text = valueField.getText();

			if (!text.isEmpty()) {

				return text;
			}
		}

		return null;
	}

	boolean enableOk() {

		return !valueField.getText().equals("");
	}
}


