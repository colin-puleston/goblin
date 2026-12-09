package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public class IdPatterns {

	static public final IdPatterns CORE_ONLY_PATTERNS = new IdPatterns();

	private StringPattern namePattern;
	private StringPattern labelPattern;

	public IdPatterns(StringPattern namePattern, StringPattern labelPattern) {

		this.namePattern = namePattern;
		this.labelPattern = labelPattern;
	}

	public boolean coreOnlyPatterns() {

		return namePattern.coreOnlyPattern() && labelPattern.coreOnlyPattern();
	}

	public StringPattern getNamePattern() {

		return namePattern;
	}

	public StringPattern getLabelPattern() {

		return labelPattern;
	}

	EntityId trimFrom(EntityId id) {

		return new DynamicId(
					namePattern.trimFrom(id.getName()),
					labelPattern.trimFrom(id.getLabel()));
	}

	EntityId affixTo(EntityId id) {

		return new DynamicId(
					namePattern.affixTo(id.getName()),
					labelPattern.affixTo(id.getLabel()));
	}

	private IdPatterns() {

		this(StringPattern.CORE_ONLY_PATTERN, StringPattern.CORE_ONLY_PATTERN);
	}
}
