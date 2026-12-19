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

import java.awt.event.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
class AutoGenInitialisationHandler {

	private InitialAutoGenResults results;

	private class ResultsReporter extends WindowAdapter {

		private Goblin goblin;

		public void windowOpened(WindowEvent e) {

			displayReport();

			goblin.removeWindowListener(this);
		}

		ResultsReporter(Goblin goblin) {

			this.goblin = goblin;

			goblin.addWindowListener(this);
		}
	}

	AutoGenInitialisationHandler(Goblin goblin, Model model) {

		results = model.initialiseAutoGeneration();

		if (anyAutoUpdates()) {

			new ResultsReporter(goblin);
		}
	}

	boolean anyAutoUpdates() {

		return results.anyAutoUpdates();
	}

	private void displayReport() {

		StringBuilder info = new StringBuilder();

		info.append("AUTO-GENERATION: Initial Alignment");
		info.append("\n\n");
		info.append("Automatic updates of the model structure have occurred, ");
		info.append("\n");
		info.append("involving the following attributes:");
		info.append("\n\n");

		for (Attribute attribute : results.getUpdateSources()) {

			info.append("    ");
			info.append(attribute.toString());
			info.append("\n");
		}

		info.append("\n");
		info.append("Possible updates include additions and/or deletions of");
		info.append("\n");
		info.append("constraints and/or target-concepts,");
		info.append("\n\n");

		InfoDisplay.inform(info.toString());
	}
}
