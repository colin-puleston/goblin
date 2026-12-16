package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public enum Extensibility {

	ANY,
	AUTO,
	NONE;

	public boolean user() {

		return this == ANY;
	}

	public boolean auto() {

		return this != NONE;
	}

	public boolean none() {

		return this == NONE;
	}
}
