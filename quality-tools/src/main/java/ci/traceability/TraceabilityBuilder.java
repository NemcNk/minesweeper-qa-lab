package ci.traceability;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
        return new TraceabilityReport(rows, unknown, untraced, tests);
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
