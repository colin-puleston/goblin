package uk.ac.manchester.cs.goblin.model;

/**
 * @author Colin Puleston
 */
public class AutoGenSpec {

	static public final AutoGenSpec NO_AUTOGEN = new AutoGenSpec();

	private IdPatterns sourceConceptIdPatterns;
	private IdPatterns targetConceptIdPatterns;

	public AutoGenSpec(IdPatterns targetConceptIdPatterns) {

		this(IdPatterns.CORE_ONLY_PATTERNS, targetConceptIdPatterns);
	}

	public AutoGenSpec(
				IdPatterns sourceConceptIdPatterns,
				IdPatterns targetConceptIdPatterns) {

		this.sourceConceptIdPatterns = sourceConceptIdPatterns;
		this.targetConceptIdPatterns = targetConceptIdPatterns;
	}

	public boolean autoGenEnabled() {

		return !sourceConceptIdPatterns.coreOnlyPatterns()
				|| !targetConceptIdPatterns.coreOnlyPatterns();
	}

	public IdPatterns getSourceConceptIdPatterns() {

		return sourceConceptIdPatterns;
	}

	public IdPatterns getTargetConceptIdPatterns() {

		return targetConceptIdPatterns;
	}

	EntityId deriveTargetConceptId(EntityId sourceId) {

		return targetConceptIdPatterns.affixTo(deriveCoreConceptId(sourceId));
	}

	private AutoGenSpec() {

		this(IdPatterns.CORE_ONLY_PATTERNS, IdPatterns.CORE_ONLY_PATTERNS);
	}

	private EntityId deriveCoreConceptId(EntityId sourceId) {

		return sourceConceptIdPatterns.trimFrom(sourceId);
	}
}
