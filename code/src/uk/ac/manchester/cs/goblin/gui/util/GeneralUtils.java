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

package uk.ac.manchester.cs.goblin.gui.util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * @author Colin Puleston
 */
public class GeneralUtils {

	static private final int GAP = 10;

	static public Border createGapBorder() {

		return new EmptyBorder(GAP, GAP, GAP, GAP);
	}

	static public Component createStrut(boolean horizontal) {

		return horizontal ? createHorizontalStrut() : createVerticalStrut();
	}

	static public Component createHorizontalStrut() {

		return Box.createHorizontalStrut(GAP);
	}

	static public Component createVerticalStrut() {

		return Box.createVerticalStrut(GAP);
	}

	static public void setRecursiveEnabling(Container container, boolean enable) {

		container.setEnabled(enable);

		setDescendantEnabling(container, enable);
	}

	static private void setDescendantEnabling(Container container, boolean enable) {

		for (Component child : container.getComponents()) {

			child.setEnabled(enable);

			if (child instanceof Container) {

				setDescendantEnabling((Container)child, enable);
			}
		}
	}
}