package ci.traceability;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Matches the requirements of the SRS with the tests of a run.
 */
public final class TraceabilityBuilder {

    /**
     * Prevents instantiation of this utility class.
     */
    private TraceabilityBuilder() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Builds the traceability report.
     *
     * @param requirements requirements of the SRS
     * @param tests tests of the run
     * @param manual explanations for requirements verified manually,
     *               keyed by requirement ID
     * @return the report
     */
    public static TraceabilityReport build(
            final List<Requirement> requirements,
            final List<TestResult> tests,
            final Map<String, String> manual
    ) {
        return build(requirements, tests, manual, List.of());
    }

    /** Builds the report including acceptance criteria.
     *
     * @param requirements requirements of the SRS
     * @param tests tests of the run
     * @param manual requirements verified manually
     * @param checks manual checks of acceptance criteria
     * @return the report
     */
    public static TraceabilityReport build(
            final List<Requirement> requirements,
            final List<TestResult> tests,
            final Map<String, String> manual,
            final List<ManualCriterion> checks
    ) {
        final Map<String, List<TestResult>> byRequirement =
                new LinkedHashMap<>();
        final List<TestResult> untraced = new ArrayList<>();
        for (final TestResult test : tests) {
            if (test.requirements().isEmpty()) {
                untraced.add(test);
            }
            for (final String id : test.requirements()) {
                byRequirement.computeIfAbsent(id, k -> new ArrayList<>())
                        .add(test);
            }
        }

        final List<RequirementCoverage> rows = new ArrayList<>();
        final List<String> known = new ArrayList<>();
        for (final Requirement requirement : requirements) {
            known.add(requirement.id());
            rows.add(coverageOf(
                    requirement,
                    byRequirement.getOrDefault(requirement.id(), List.of()),
                    manual
            ));
        }

        final Map<String, List<String>> unknown = new TreeMap<>();
        for (final Map.Entry<String, List<TestResult>> entry
                : byRequirement.entrySet()) {
            if (!known.contains(entry.getKey())) {
                unknown.put(entry.getKey(), entry.getValue().stream()
                        .map(t -> t.fullName().isEmpty()
                                ? t.name() : t.fullName())
                        .toList());
            }
        }
        final List<String> problems = new ArrayList<>();
        final List<CriterionCoverage> criteria =
                criteriaOf(requirements, tests, checks, problems);
        return new TraceabilityReport(
                rows, unknown, untraced, tests, criteria, problems);
    }

    /**
     * Builds acceptance criterion coverage entries from requirements,
     * test results, and manual checks.
     *
     * <p>Collects all known requirement/criterion pairs, associates
     * automated tests and manual checks with them, and identifies
     * invalid or unknown criterion references.
     *
     * <p>Criteria are processed in the order in which they appear
     * in the requirements.
     *
     * @param requirements list of requirements and their acceptance criteria
     * @param tests list of automated test results
     * @param checks list of manual and exploratory checks
     * @param problems output list for invalid or unresolved references
     * @return coverage entries for all known acceptance criteria,
     *         or an empty list if no criteria are defined
     */
    private static List<CriterionCoverage> criteriaOf(
            final List<Requirement> requirements,
            final List<TestResult> tests,
            final List<ManualCriterion> checks,
            final List<String> problems
    ) {
        final Set<String> known = new LinkedHashSet<>();
        requirements.forEach(r -> r.criteria()
                .forEach(n -> known.add(r.id() + "/AC-" + n)));
        if (known.isEmpty()) {
            return List.of();
        }

        final Map<String, List<TestResult>> byKey = new LinkedHashMap<>();
        for (final TestResult test : tests) {
            for (final String key : test.criteria()) {
                final String problem = problemOf(test, key, known);
                if (problem.isEmpty()) {
                    byKey.computeIfAbsent(key, k -> new ArrayList<>())
                            .add(test);
                } else {
                    problems.add(problem + " (test: " + test.name() + ")");
                }
            }
        }
        checks.stream()
                .filter(c -> !known.contains(c.key()))
                .forEach(c -> problems.add("the manual list names an unknown"
                        + " criterion " + c.key() + " (" + c.checkId() + ")"));

        final List<CriterionCoverage> result = new ArrayList<>();
        for (final Requirement requirement : requirements) {
            for (final int number : requirement.criteria()) {
                final String key = requirement.id() + "/AC-" + number;
                final List<TestResult> own =
                        byKey.getOrDefault(key, List.of());
                final List<ManualCriterion> manual = checks.stream()
                        .filter(c -> c.key().equals(key))
                        .toList();
                result.add(new CriterionCoverage(requirement, number, own,
                        statusOf(own, manual), manual));
            }
        }
        return result;
    }

    /**
     * Validates a test's reference to an acceptance criterion.
     *
     * <p>Checks that the criterion key contains a requirement ID,
     * refers to a known criterion, and that the test explicitly
     * links to the corresponding requirement.
     *
     * @param test test result containing the criterion reference
     * @param key acceptance criterion key in {@code REQ-ID/AC-number} format
     * @param known set of known requirement/criterion keys
     * @return an empty string if the reference is valid,
     *         or an error description otherwise
     */
    private static String problemOf(
            final TestResult test,
            final String key,
            final Set<String> known
    ) {
        final int slash = key.indexOf('/');
        if (slash < 0) {
            return key + " has no requirement ID, but the test does not "
                    + "link exactly one requirement";
        }
        if (!known.contains(key)) {
            return "unknown criterion " + key;
        }
        if (!test.requirements().contains(key.substring(0, slash))) {
            return "criterion " + key + " without @TmsLink to its requirement";
        }
        return "";
    }

    /**
     * Determines the coverage status of an acceptance criterion
     * based on its automated test results and manual checks.
     *
     * <p>Status precedence:
     * <ul>
     *     <li>{@link CoverageStatus#MANUAL} if there are no automated tests
     *         but at least one manual test case exists.</li>
     *     <li>{@link CoverageStatus#NO_TESTS} if neither automated tests
     *         nor manual test cases exist.</li>
     *     <li>{@link CoverageStatus#FAILED} if at least one automated
     *         test has failed.</li>
     *     <li>{@link CoverageStatus#PASSED} if at least one automated
     *         test has passed and none have failed.</li>
     *     <li>{@link CoverageStatus#SKIPPED} otherwise.</li>
     * </ul>
     *
     * @param tests automated test results associated with the criterion
     * @param checks manual and exploratory checks associated with the criterion
     * @return calculated coverage status
     */
    private static CoverageStatus statusOf(
            final List<TestResult> tests,
            final List<ManualCriterion> checks
    ) {
        if (tests.isEmpty()) {
            return checks.stream().anyMatch(ManualCriterion::isTestCase)
                    ? CoverageStatus.MANUAL : CoverageStatus.NO_TESTS;
        }
        if (tests.stream().anyMatch(TestResult::isRed)) {
            return CoverageStatus.FAILED;
        }
        return tests.stream().anyMatch(TestResult::isGreen)
                ? CoverageStatus.PASSED : CoverageStatus.SKIPPED;
    }

    /**
     * Calculates the verification state of one requirement.
     *
     * @param requirement the requirement
     * @param tests tests linked to it
     * @param manual explanations for requirements verified manually
     * @return the verification state
     */
    private static RequirementCoverage coverageOf(
            final Requirement requirement,
            final List<TestResult> tests,
            final Map<String, String> manual
    ) {
        final int passed =
                (int) tests.stream().filter(TestResult::isGreen).count();
        final int failed =
                (int) tests.stream().filter(TestResult::isRed).count();
        final int skipped = tests.size() - passed - failed;

        final CoverageStatus status;
        if (tests.isEmpty()) {
            status = manual.containsKey(requirement.id())
                    ? CoverageStatus.MANUAL : CoverageStatus.NO_TESTS;
        } else if (failed > 0) {
            status = CoverageStatus.FAILED;
        } else if (passed > 0) {
            status = CoverageStatus.PASSED;
        } else {
            status = CoverageStatus.SKIPPED;
        }

        final List<String> levels = TestResult.LEVELS.stream()
                .filter(level -> tests.stream()
                        .anyMatch(t -> t.levels().contains(level)))
                .toList();

        return new RequirementCoverage(
                requirement,
                tests,
                passed,
                failed,
                skipped,
                status,
                levels,
                manual.getOrDefault(requirement.id(), "")
        );
    }
}
