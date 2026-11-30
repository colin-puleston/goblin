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

import uk.ac.manchester.cs.goblin.model.*;

/**
 * @author Colin Puleston
 */
class StringPatternInputter extends StringValueInputter {

	static private final long serialVersionUID = -1;

	static private final String TITLE_FORMAT = "Enter %s pattern";
	static private final String PREFIX_TITLE = "Prefix";
	static private final String SUFFIX_TITLE = "Suffix";

	static private final Dimension WINDOW_SIZE = new Dimension(300, 220);

	private ValueField prefixField = new ValueField(PREFIX_TITLE);
	private ValueField suffixField = new ValueField(SUFFIX_TITLE);

	private CurrentAffixes initialAffixes;

	private class CurrentAffixes {

		private String prefix;
		private String suffix;

		CurrentAffixes() {

			prefix = prefixField.getText();
			suffix = suffixField.getText();
		}

		boolean equalAffixes(CurrentAffixes other) {

			return other.prefix.equals(prefix) && other.suffix.equals(suffix);
		}

		StringPattern toPattern() {

			if (prefix.equals("") && suffix.equals("")) {

				return StringPattern.CORE_ONLY_PATTERN;
			}

			return new StringPattern(prefix, suffix);
		}
	}

	StringPatternInputter(JComponent parent, StringPattern initialPattern, String stringRole) {

		super(parent, String.format(TITLE_FORMAT, stringRole));

		setPreferredSize(WINDOW_SIZE);

		prefixField.setText(initialPattern.getPrefix());
		suffixField.setText(initialPattern.getSuffix());

		addField(prefixField);
		addField(suffixField);

		initialAffixes = new CurrentAffixes();

		display();
	}

	StringPattern getInputPatternOrNull() {

		if (!cancelled()) {

			CurrentAffixes inputAffixes = new CurrentAffixes();

			if (affixesUpdated(inputAffixes)) {

				return inputAffixes.toPattern();
			}
		}

		return null;
	}

	boolean enableOk() {

		return affixesUpdated(new CurrentAffixes());
	}

	private boolean affixesUpdated(CurrentAffixes inputAffixes) {

		return !inputAffixes.equalAffixes(initialAffixes);
	}
}


