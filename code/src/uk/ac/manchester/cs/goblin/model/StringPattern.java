package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public class StringPattern {

	static public final StringPattern CORE_ONLY_PATTERN = new StringPattern("", "");

	private String prefix;
	private String suffix;

	public boolean coreOnlyPattern() {

		return prefix.equals("") && suffix.equals("");
	}

	public String getPrefix() {

		return prefix;
	}

	public String getSuffix() {

		return suffix;
	}

	public StringPattern(String prefix, String suffix) {

		this.prefix = prefix;
		this.suffix = suffix;
	}
}
