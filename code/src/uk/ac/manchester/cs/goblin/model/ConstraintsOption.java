package uk.ac.manchester.cs.goblin.model;

import java.util.*;

/**
 * @author Colin Puleston
 */
public enum ConstraintsOption {

	VALID_VALUES_ONLY {

		public boolean validValues() {

			return true;
		}
	},

	SINGLE_IMPLIED_VALUES_ONLY {

		public boolean singleImpliedValues() {

			return true;
		}
	},

	MULTI_IMPLIED_VALUES_ONLY {

		public ConstraintsOption toAutoGenOption() {

			return SINGLE_IMPLIED_VALUES_ONLY;
		}

		public boolean multiImpliedValues() {

			return true;
		}
	},

	VALID_AND_SINGLE_IMPLIED_VALUES {

		public boolean validValues() {

			return true;
		}

		public boolean singleImpliedValues() {

			return true;
		}
	},

	VALID_AND_MULTI_IMPLIED_VALUES {

		public ConstraintsOption toAutoGenOption() {

			return VALID_AND_SINGLE_IMPLIED_VALUES;
		}

		public boolean validValues() {

			return true;
		}

		public boolean multiImpliedValues() {

			return true;
		}
	};

	static public ConstraintsOption[] autoGenOptions() {

		return new ConstraintsOption[]
					{VALID_VALUES_ONLY,
					SINGLE_IMPLIED_VALUES_ONLY,
					VALID_AND_SINGLE_IMPLIED_VALUES};
	}

	public String toString() {

		String s = name();

		s = s.replaceAll("_AND_", "-VALUES + ");
		s = s.replaceAll("_ONLY", "");
		s = s.replaceAll("_", "-");

		return s;
	}

	public boolean autoGenOption() {

		return !multiImpliedValues();
	}

	public ConstraintsOption toAutoGenOption() {

		return this;
	}

	public boolean validValues() {

		return false;
	}

	public boolean singleImpliedValues() {

		return false;
	}

	public boolean multiImpliedValues() {

		return false;
	}

	public boolean impliedValues() {

		return singleImpliedValues() || multiImpliedValues();
	}
}
