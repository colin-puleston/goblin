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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.BorderLayout;
import javax.swing.*;

import uk.ac.manchester.cs.mekon_util.gui.*;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
class AutoGenSpecEditDialog extends ValueSetsDialog {

	static private final long serialVersionUID = -1;

	static private final String TITLE_FORMAT = "Attibute %s auto-generation";

	static private final String SOURCE_CONCEPT_DESCRIPTOR = "Source";
	static private final String TARGET_CONCEPT_DESCRIPTOR = "Target";
	static private final String NAME_ROLE_DEFAULT_VERSION = "Name";
	static private final String LABEL_ROLE_DEFAULT_VERSION = "Label";

	static private final String CONCEPT_ID_PATTERNS_TITLE_FORMAT = "%s concept identity";
	static private final String STRING_PATTERN_TITLE_FORMAT = "%s pattern";
	static private final String STRING_PATTERN_VALUE_FORMAT = "%s<CORE-%s>%s";

	static private final Dimension WINDOW_SIZE = new Dimension(500, 400);
	static private final int GAP_SIZE = 10;

	private AutoGenSpec initialSpec;

	private ConceptIdPatternsPanel sourceConceptIdPatterns
										= new SourceConceptIdPatternsPanel();
	private ConceptIdPatternsPanel targetConceptIdPatterns
										= new TargetConceptIdPatternsPanel();

	private abstract class ConceptIdPatternsPanel extends ValuesPanel {

		static private final long serialVersionUID = -1;

		private IdStringPatternValue namePattern = new NamePatternValue();
		private IdStringPatternValue labelPattern = new LabelPatternValue();

		private abstract class IdStringPatternValue extends EditableValue<StringPattern> {

			String getTitle() {

				return String.format(
							STRING_PATTERN_TITLE_FORMAT,
							getStringRoleDefaultVersion());
			}

			boolean isSet() {

				return super.isSet() && !get().equals(StringPattern.CORE_ONLY_PATTERN);
			}

			Color getTextColour() {

				return ValueTextColour.CONCEPT_VALUE;
			}

			String valueToText(StringPattern value) {

				String prefix = value.getPrefix();
				String suffix = value.getSuffix();
				String strRole = getStringRoleDefaultVersion().toUpperCase();

				return String.format(STRING_PATTERN_VALUE_FORMAT, prefix, strRole, suffix);
			}

			StringPattern checkInput() {

				return createPatternInputter().getInputPatternOrNull();
			}

			abstract String getStringRoleDefaultVersion();

			abstract StringPatternInputter createPatternInputter(
												JComponent parent,
												StringPattern initialPattern,
												String stringRole);

			private StringPatternInputter createPatternInputter() {

				String strRole = getStringRoleDefaultVersion().toLowerCase();

				return createPatternInputter(ConceptIdPatternsPanel.this, get(), strRole);
			}
		}

		private class NamePatternValue extends IdStringPatternValue {

			String getStringRoleDefaultVersion() {

				return NAME_ROLE_DEFAULT_VERSION;
			}

			StringPatternInputter createPatternInputter(
										JComponent parent,
										StringPattern initialPattern,
										String stringRole) {

				return new IdNamePatternInputter(parent, initialPattern, stringRole);
			}
		}

		private class LabelPatternValue extends IdStringPatternValue {

			String getStringRoleDefaultVersion() {

				return LABEL_ROLE_DEFAULT_VERSION;
			}

			StringPatternInputter createPatternInputter(
										JComponent parent,
										StringPattern initialPattern,
										String stringRole) {

				return new StringPatternInputter(parent, initialPattern, stringRole);
			}
		}

		ConceptIdPatternsPanel(String conceptRole) {

			TitledPanels.setTitle(this, createTitle(conceptRole));

			IdPatterns idPatterns = getInitialOrCoreOnlyPatterns();

			namePattern.set(idPatterns.getNamePattern());
			labelPattern.set(idPatterns.getLabelPattern());

			populate();
		}

		IdPatterns getInputPatterns() {

			return new IdPatterns(namePattern.get(), labelPattern.get());
		}

		IdPatterns getInputPatternsOrNull() {

			if (namePattern.isSet()) {

				return getInputPatterns();
			}

			return null;
		}

		abstract IdPatterns getInitialPatterns();

		abstract boolean allRequiredValuesPresent();

		private String createTitle(String conceptRole) {

			return String.format(CONCEPT_ID_PATTERNS_TITLE_FORMAT, conceptRole);
		}

		private IdPatterns getInitialOrCoreOnlyPatterns() {

			return initialSpec != null
					? getInitialPatterns()
					: IdPatterns.CORE_ONLY_PATTERNS;
		}
	}

	private class SourceConceptIdPatternsPanel extends ConceptIdPatternsPanel {

		static private final long serialVersionUID = -1;

		SourceConceptIdPatternsPanel() {

			super(SOURCE_CONCEPT_DESCRIPTOR);
		}

		IdPatterns getInitialPatterns() {

			return initialSpec.getSourceConceptIdPatterns();
		}

		boolean allRequiredValuesPresent() {

			return allValuesPresent() || noValuesPresent();
		}
	}

	private class TargetConceptIdPatternsPanel extends ConceptIdPatternsPanel {

		static private final long serialVersionUID = -1;

		TargetConceptIdPatternsPanel() {

			super(TARGET_CONCEPT_DESCRIPTOR);
		}

		IdPatterns getInitialPatterns() {

			return initialSpec.getTargetConceptIdPatterns();
		}

		boolean allRequiredValuesPresent() {

			return allValuesPresent();
		}
	}

	AutoGenSpecEditDialog(AutoGenSpec initialSpec, String attributeLabel) {

		super(String.format(TITLE_FORMAT, attributeLabel));

		this.initialSpec = initialSpec;

		setPreferredSize(WINDOW_SIZE);

		displayValueSets(createValueSetsComponent());
	}

	AutoGenSpec getInputSpecOrNull() {

		return okSelected() ? getInputSpec() : null;
	}

	private JComponent createValueSetsComponent() {

		JPanel panel = new JPanel();

		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

		panel.add(sourceConceptIdPatterns);
		panel.add(targetConceptIdPatterns);

		return panel;
	}

	boolean enableOk() {

		if (super.enableOk()) {

			if (initialSpec == null || !getInputSpec().equals(initialSpec)) {

				return true;
			}
		}

		return false;
	}

	ValuesPanel[] getValuesPanels() {

		return new ValuesPanel[]{
					sourceConceptIdPatterns,
					targetConceptIdPatterns};
	}

	boolean allRequiredValuesPresent(ValuesPanel valuesPanel) {

		return ((ConceptIdPatternsPanel)valuesPanel).allRequiredValuesPresent();
	}

	private AutoGenSpec getInputSpec() {

		IdPatterns srcIds = sourceConceptIdPatterns.getInputPatternsOrNull();
		IdPatterns tgtIds = targetConceptIdPatterns.getInputPatterns();

		return srcIds != null ? new AutoGenSpec(srcIds, tgtIds) : new AutoGenSpec(tgtIds);
	}
}
