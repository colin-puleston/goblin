package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public enum Extensibility {

	USER_AND_AUTO,
	AUTO_ONLY,
	NONE;

	public boolean user() {

		return this == USER_AND_AUTO;
	}

	public boolean auto() {

		return this != NONE;
	}

	public boolean none() {

		return this == NONE;
	}
}
