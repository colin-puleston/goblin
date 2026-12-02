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
import java.awt.Color;

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.config.*;
import uk.ac.manchester.cs.goblin.io.config.*;

/**
 * @author Colin Puleston
 */
abstract class ConfigObjectValuesPanel extends ValuesPanel {

	static private final long serialVersionUID = -1;

	private EditManager editManager;
	private boolean reEditingValues = false;

	abstract class HierarchyValue extends EditableValue<CoreHierarchyConfig> {

		void initialise(EntityId rootConceptId) {

			initialise(editManager.getModelConfig().getHierarchy(rootConceptId));
		}

		Color getTextColour() {

			return ValueTextColour.CONCEPT_VALUE;
		}

		CoreHierarchyConfig checkInput() {

			return createSelector().getSelectionOrNull();
		}

		String valueToText(CoreHierarchyConfig value) {

			return value.getLabel();
		}

		List<CoreHierarchyConfig> getOptions() {

			return editManager.getHierarchies();
		}

		private HierarchySelector createSelector() {

			return new HierarchySelector(getOptions());
		}
	}

	abstract class EntityIdValue extends EditableValue<EntityId> {

		EntityId checkInput() {

			ConfigEntitySelectorDialog dialog = createSelectorDialog();

			configureSelectorDialog(dialog);

			dialog.display();

			return dialog.getSelectionIdOrNull();
		}

		abstract ConfigEntitySelectorDialog createSelectorDialog();

		void configureSelectorDialog(ConfigEntitySelectorDialog dialog) {
		}
	}

	abstract class ConceptIdValue extends EntityIdValue {

		Color getTextColour() {

			return ValueTextColour.CONCEPT_VALUE;
		}

		ConfigEntitySelectorDialog createSelectorDialog() {

			return new ConceptSelectorDialog(ConfigObjectValuesPanel.this, getOntology());
		}
	}

	abstract class PropertyIdValue extends EntityIdValue {

		Color getTextColour() {

			return ValueTextColour.PROPERTY_VALUE;
		}

		ConfigEntitySelectorDialog createSelectorDialog() {

			return new PropertySelectorDialog(ConfigObjectValuesPanel.this, getOntology());
		}
	}

	abstract class ConfigObjectValuesInitialiser<C extends ConfigObject<?>> {

		private C valuesContainer;

		private class ValuesUpdateListener implements ConfigUpdateListener {

			public void onUpdate() {

				initialiseValues(valuesContainer);

				repopulate();
			}

			ValuesUpdateListener() {

				valuesContainer.addDataFieldUpdateListener(this);
			}
		}

		ConfigObjectValuesInitialiser(C valuesContainer) {

			this.valuesContainer = valuesContainer;
		}

		void activate() {

			initialiseValues(valuesContainer);

			new ValuesUpdateListener();
		}

		abstract void initialiseValues(C valuesContainer);
	}

	ConfigObjectValuesPanel(EditManager editManager) {

		this.editManager = editManager;
	}

	void populate(ConfigObjectValuesInitialiser<?> valuesInitialiser) {

		reEditingValues = true;

		valuesInitialiser.activate();

		populate();
	}

	boolean repopulateOnValueEdits() {

		return !reEditingValues;
	}

	private ConfigOntology getOntology() {

		return editManager.getOntology();
	}
}
