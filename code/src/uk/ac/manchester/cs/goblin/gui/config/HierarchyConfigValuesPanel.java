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

import uk.ac.manchester.cs.goblin.model.*;
import uk.ac.manchester.cs.goblin.config.*;
import uk.ac.manchester.cs.goblin.io.config.*;
import uk.ac.manchester.cs.goblin.gui.util.*;

/**
 * @author Colin Puleston
 */
class HierarchyConfigValuesPanel extends ConfigObjectValuesPanel {

	static private final long serialVersionUID = -1;

	private EditManager editManager;

	private RootConceptId rootConceptId = new RootConceptId();
	private ExtensibilityOption extensibilityOption = new ExtensibilityOption();
	private ModifiersEnabledOption modifiersEnabledOption = new ModifiersEnabledOption();

	private enum ModifiersEnabled {

		ENABLED, NOT_ENABLED;

		static ModifiersEnabled getCurrentFor(CoreHierarchyConfig hierarchy) {

			return hierarchy.modifiersEnabled() ? ENABLED : NOT_ENABLED;
		}

		boolean enabled() {

			return this == ENABLED;
		}
	}

	private class RootConceptId extends ConceptIdValue {

		String getTitle() {

			return "Root concept";
		}

		void initialise(CoreHierarchyConfig hierarchy) {

			initialise(hierarchy.getRootConceptId());
		}

		void configureSelectorDialog(ConfigEntitySelectorDialog dialog) {

			dialog.setExclusionSeedEntityIds(getCurrentHierarchyRootConceptIds());
		}

		private List<EntityId> getCurrentHierarchyRootConceptIds() {

			List<EntityId> roots = new ArrayList<EntityId>();

			for (CoreHierarchyConfig hierarchy : editManager.getHierarchies()) {

				roots.add(hierarchy.getRootConceptId());
			}

			return roots;
		}
	}

	private class ExtensibilityOption extends EnumValue<Extensibility> {

		String getTitle() {

			return "Hierarchy extensibility";
		}

		void initialise(CoreHierarchyConfig hierarchy) {

			initialise(hierarchy.getExtensibility());
		}

		Extensibility[] getOptions() {

			return Extensibility.values();
		}
	}

	private class ModifiersEnabledOption extends EnumValue<ModifiersEnabled> {

		String getTitle() {

			return "Modifiers enabled";
		}

		void initialise(CoreHierarchyConfig hierarchy) {

			initialise(ModifiersEnabled.getCurrentFor(hierarchy));
		}

		ModifiersEnabled[] getOptions() {

			return ModifiersEnabled.values();
		}
	}

	private class HierarchyValuesInitialiser extends ConfigObjectValuesInitialiser<CoreHierarchyConfig> {

		HierarchyValuesInitialiser(CoreHierarchyConfig hierarchy) {

			super(hierarchy);
		}

		void initialiseValues(CoreHierarchyConfig hierarchy) {

			rootConceptId.initialise(hierarchy);
			extensibilityOption.initialise(hierarchy);
			modifiersEnabledOption.initialise(hierarchy);
		}
	}

	HierarchyConfigValuesPanel(EditManager editManager) {

		super(editManager);

		this.editManager = editManager;

		populate();
	}

	HierarchyConfigValuesPanel(EditManager editManager, CoreHierarchyConfig hierarchy) {

		super(editManager);

		this.editManager = editManager;

		populate(new HierarchyValuesInitialiser(hierarchy));
	}

	void createHierarchy(ModelSectionConfig section) {

		section.addCoreHierarchy(
			rootConceptId.get(),
			extensibilityOption.get(),
			modifiersEnabledOption.get().enabled());
	}

	void updateHierarchy(CoreHierarchyConfig config) {

		config.resetRootConceptId(rootConceptId.get());
		config.resetExtensibility(extensibilityOption.get());
		config.resetModifiersEnabled(modifiersEnabledOption.get().enabled());
	}
}
