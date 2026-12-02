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
	private UserExtensibilityOption userExtensibilityOption = new UserExtensibilityOption();
	private DynamicAttrConstraintsOption dynamicAttrConstraintsOption = new DynamicAttrConstraintsOption();

	private enum UserExtensibility {

		EXTENSIBLE,
		FIXED;

		static UserExtensibility get(boolean userExtensibile) {

			return userExtensibile ? EXTENSIBLE : FIXED;
		}

		boolean userExtensibile() {

			return this == EXTENSIBLE;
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

	private class UserExtensibilityOption extends EnumValue<UserExtensibility> {

		String getTitle() {

			return "Hierarchy user-extensibility";
		}

		void initialise(CoreHierarchyConfig hierarchy) {

			initialise(UserExtensibility.get(hierarchy.userExtensibile()));
		}

		UserExtensibility[] getOptions() {

			return UserExtensibility.values();
		}
	}

	private class DynamicAttrConstraintsOption extends EnumValue<ConstraintsOption> {

		String getTitle() {

			return "Dynamic-attribute constraints option";
		}

		void initialise(CoreHierarchyConfig hierarchy) {

			initialise(hierarchy.getDynamicAttributeConstraintsOption());
		}

		ConstraintsOption[] getOptions() {

			return ConstraintsOption.values();
		}
	}

	private class HierarchyValuesInitialiser extends ConfigObjectValuesInitialiser<CoreHierarchyConfig> {

		HierarchyValuesInitialiser(CoreHierarchyConfig hierarchy) {

			super(hierarchy);
		}

		void initialiseValues(CoreHierarchyConfig hierarchy) {

			rootConceptId.initialise(hierarchy);
			userExtensibilityOption.initialise(hierarchy);
			dynamicAttrConstraintsOption.initialise(hierarchy);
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

		section.addHierarchy(
			rootConceptId.get(),
			userExtensibilityOption.get().userExtensibile(),
			dynamicAttrConstraintsOption.get());
	}

	void updateHierarchy(CoreHierarchyConfig config) {

		config.resetRootConceptId(rootConceptId.get());
		config.resetUserExtensibile(userExtensibilityOption.get().userExtensibile());
		config.resetDynamicAttributeConstraintsOption(dynamicAttrConstraintsOption.get());
	}
}
