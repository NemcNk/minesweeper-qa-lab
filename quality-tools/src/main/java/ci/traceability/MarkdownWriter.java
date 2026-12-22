package ci.traceability;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Writes the traceability matrix as a Markdown document.
 */
public final class MarkdownWriter {

    /** Percentage multiplier. */
    private static final int PERCENT = 100;

    /**
     * Prevents instantiation of this utility class.
     */
    private MarkdownWriter() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Writes the matrix to a file.
     *
     * @param file target file
     * @param report matched requirements and tests
     * @param srsName file name of the SRS, shown in the header
     * @param generatedAt generation time as text, shown in the header
     * @throws IOException if the file cannot be written
     */
    public static void write(
            final Path file,
            final TraceabilityReport report,
            final String srsName,
            final String generatedAt
    ) throws IOException {
        Files.writeString(
                file,
                render(report, srsName, generatedAt),
                StandardCharsets.UTF_8
        );
    }

    /**
     * Renders the matrix as Markdown text.
     *
     * @param report matched requirements and tests
     * @param srsName file name of the SRS
     * @param generatedAt generation time as text
     * @return Markdown text
     */
    public static String render(
            final TraceabilityReport report,
            final String srsName,
            final String generatedAt
    ) {
        final List<String> out = new ArrayList<>();
        out.add("# Traceability matrix: requirements ↔ tests");
        out.add("");
        out.add("Generated: " + generatedAt + ". SRS: `" + srsName + "`. "
                + "Generated automatically from Allure results; "
                + "do not edit by hand.");
        out.add("");
        summary(out, report);
        matrix(out, report);
        criteria(out, report);
        manualChecks(out, report);
        labelProblems(out, report);
        gaps(out, report);
        singleTest(out, report);
        unknown(out, report);
        testsPerRequirement(out, report);
        untraced(out, report);
        return String.join("\n", out) + "\n";
    }

    /**
     * Adds the summary table.
     *
     * @param out output lines
     * @param report the report
     */
    private static void summary(
            final List<String> out,
            final TraceabilityReport report
    ) {
        final int total = report.rows().size();
        final long covered = report.count(CoverageStatus.PASSED)
                + report.count(CoverageStatus.FAILED)
                + report.count(CoverageStatus.SKIPPED);

        out.add("## Summary");
        out.add("");
        out.add("| Metric | Value |");
        out.add("|---|---|");
        out.add("| Requirements in SRS | " + total + " |");
        out.add("| With automated tests | " + covered + " ("
                + covered * PERCENT / Math.max(total, 1) + " %) |");
        out.add("| Passed (all linked tests green) | "
                + report.count(CoverageStatus.PASSED) + " |");
        out.add("| Failed (at least one linked test red) | "
                + report.count(CoverageStatus.FAILED) + " |");
        out.add("| Only skipped tests | "
                + report.count(CoverageStatus.SKIPPED) + " |");
        out.add("| Verified manually (no automated test) | "
                + report.count(CoverageStatus.MANUAL) + " |");
        out.add("| **No tests** | **"
                + report.count(CoverageStatus.NO_TESTS) + "** |");
        if (!report.criteria().isEmpty()) {
            out.add("| Acceptance criteria in SRS | "
                    + report.criteria().size() + " |");
            out.add("| Criteria with passed automated tests | "
                    + report.countCriteria(CoverageStatus.PASSED) + " |");
            out.add("| Criteria with failed tests | "
                    + report.countCriteria(CoverageStatus.FAILED) + " |");
            out.add("| Criteria with only skipped tests | "
                    + report.countCriteria(CoverageStatus.SKIPPED) + " |");
            out.add("| Criteria with a manual test case only | "
                    + report.countCriteria(CoverageStatus.MANUAL) + " |");
            out.add("| **Criteria not covered** | **"
                    + report.countCriteria(CoverageStatus.NO_TESTS) + "** |");
        }
        out.add("| Tests in the run | " + report.tests().size() + " |");
        out.add("| Tests without a requirement link | "
                + report.untraced().size() + " |");
        out.add("");
    }

    /**
     * Adds the matrix table.
     *
     * @param out output lines
     * @param report the report
     */
    private static void matrix(
            final List<String> out,
            final TraceabilityReport report
    ) {
        out.add("## Matrix");
        out.add("");
        out.add("| REQ | Title | Epic | Type | Priority | Source | Tests "
                + "| Passed | Failed | Levels | Status |");
        out.add("|---|---|---|---|---|---|---:|---:|---:|---|---|");
        for (final RequirementCoverage row : report.rows()) {
            final Requirement r = row.requirement();
            out.add("| " + r.id()
                    + " | " + escape(r.title())
                    + " | " + escape(r.epic())
                    + " | " + r.type()
                    + " | " + r.priority()
                    + " | " + escape(r.source())
                    + " | " + row.total()
                    + " | " + row.passed()
                    + " | " + row.failed()
                    + " | " + String.join(", ", row.levels())
                    + " | " + row.status().label() + " |");
        }
        out.add("");
    }

    /**
     * Adds the requirements that have no automated test.
     *
     * @param out output lines
     * @param report the report
     */
    private static void gaps(
            final List<String> out,
            final TraceabilityReport report
    ) {
        out.add("## Requirements without automated tests");
        out.add("");
        final List<RequirementCoverage> gaps = report
                .withoutAutomatedTests().stream()
                .sorted(Comparator
                        .comparingInt((RequirementCoverage c) ->
                                c.requirement().priorityRank())
                        .thenComparing(c -> c.requirement().id()))
                .toList();
        if (gaps.isEmpty()) {
            out.add("None.");
        } else {
            out.add("| REQ | Title | Priority | Status | Note |");
            out.add("|---|---|---|---|---|");
            for (final RequirementCoverage row : gaps) {
                final Requirement r = row.requirement();
                out.add("| " + r.id()
                        + " | " + escape(r.title())
                        + " | " + r.priority()
                        + " | " + row.status().label()
                        + " | " + escape(row.manualNote()) + " |");
            }
        }
        out.add("");
    }

    /**
     * Adds the requirements that are covered by a single test.
     *
     * @param out output lines
     * @param report the report
     */
    private static void singleTest(
            final List<String> out,
            final TraceabilityReport report
    ) {
        out.add("## Requirements with a single test");
        out.add("");
        final List<String> single = report.rows().stream()
                .filter(r -> r.total() == 1)
                .map(r -> r.requirement().id()
                        + " (" + r.requirement().priority() + ")")
                .toList();
        out.add(single.isEmpty() ? "None." : String.join(", ", single));
        out.add("");
    }

    /**
     * Adds the tests that point to requirements missing from the SRS.
     *
     * @param out output lines
     * @param report the report
     */
    private static void unknown(
            final List<String> out,
            final TraceabilityReport report
    ) {
        if (report.unknown().isEmpty()) {
            return;
        }
        out.add("## Tests linked to unknown requirements (ERROR)");
        out.add("");
        final Map<String, List<String>> sorted =
                new TreeMap<>(report.unknown());
        for (final Map.Entry<String, List<String>> entry : sorted.entrySet()) {
            out.add("- " + entry.getKey() + ": " + entry.getValue().size()
                    + " test(s), e.g. `" + entry.getValue().get(0) + "`");
        }
        out.add("");
    }

    /**
     * Adds the list of tests for every requirement.
     *
     * @param out output lines
     * @param report the report
     */
    private static void testsPerRequirement(
            final List<String> out,
            final TraceabilityReport report
    ) {
        out.add("## Tests per requirement");
        out.add("");
        for (final RequirementCoverage row : report.rows()) {
            if (row.tests().isEmpty()) {
                continue;
            }
            out.add("### " + row.requirement().id() + " · "
                    + row.requirement().title());
            out.add("");
            out.add("| Test | Level | Status |");
            out.add("|---|---|---|");
            row.tests().stream()
                    .sorted(Comparator.comparing(TestResult::fullName))
                    .forEach(t -> out.add("| " + escape(t.name()) + " (`"
                            + escape(t.fullName()) + "`) | "
                            + String.join(", ", t.levels()) + " | "
                            + t.status() + " |"));
            out.add("");
        }
    }

    /**
     * Adds the summary of the tests without a requirement link.
     *
     * @param out output lines
     * @param report the report
     */
    private static void untraced(
            final List<String> out,
            final TraceabilityReport report
    ) {
        out.add("## Tests without a requirement link");
        out.add("");
        out.add(report.untraced().size() + " test(s). Technical checks "
                + "(argument validation, equality, layout) that have no "
                + "direct requirement are expected here; review the list "
                + "from time to time.");
        out.add("");
        final Map<String, Integer> bySuite = new TreeMap<>();
        for (final TestResult test : report.untraced()) {
            bySuite.merge(
                    test.suite().isEmpty() ? "(no suite)" : test.suite(),
                    1,
                    Integer::sum
            );
        }
        for (final Map.Entry<String, Integer> entry : bySuite.entrySet()) {
            out.add("- `" + entry.getKey() + "`: " + entry.getValue());
        }
        out.add("");
    }

    /**
     * Appends the acceptance criteria coverage section to the Markdown report.
     *
     * <p>If no criteria are available, the section is omitted.
     *
     * @param out output list of Markdown lines
     * @param report traceability report containing criterion coverage data
     */
    private static void criteria(
            final List<String> out,
            final TraceabilityReport report
    ) {
        if (report.criteria().isEmpty()) {
            return;
        }
        out.add("## Acceptance criteria");
        out.add("");
        out.add("| REQ / AC | Priority | Tests | Status | Manual checks |");
        out.add("|---|---|---:|---|---|");
        for (final CriterionCoverage row : report.criteria()) {
            out.add("| " + row.id()
                    + " | " + row.requirement().priority()
                    + " | " + row.tests().size()
                    + " | " + row.status().label()
                    + " | " + row.checkIds() + " |");
        }
        out.add("");
    }

    /**
     * Appends the manual and exploratory checks section to the Markdown report.
     *
     * <p>Collects all manual checks associated with the reported criteria.
     * If no checks are available, the section is omitted.
     *
     * <p>The generated section lists existing checks but does not indicate
     * whether they have been executed.
     *
     * @param out output list of Markdown lines
     * @param report traceability report containing criterion and check data
     */
    private static void manualChecks(
            final List<String> out,
            final TraceabilityReport report
    ) {
        final List<ManualCriterion> checks = report.criteria().stream()
                .flatMap(c -> c.checks().stream())
                .toList();
        if (checks.isEmpty()) {
            return;
        }
        out.add("## Manual and exploratory checks: REQ/AC → TC ID");
        out.add("");
        out.add("A listed check exists; this matrix does not know whether "
                + "it has been executed.");
        out.add("");
        out.add("| REQ / AC | Check ID | Kind | Reason |");
        out.add("|---|---|---|---|");
        for (final ManualCriterion check : checks) {
            out.add("| " + check.requirement() + " AC-" + check.number()
                    + " | " + check.checkId()
                    + " | " + check.kind()
                    + " | " + escape(check.reason()) + " |");
        }
        out.add("");
    }

    /**
     * Appends acceptance criteria reference problems to the Markdown report.
     *
     * <p>If no label problems are found, the section is omitted.
     * Otherwise, each problem is added as a separate Markdown list item.
     *
     * @param out output list of Markdown lines
     * @param report traceability report containing label validation problems
     */
    private static void labelProblems(
            final List<String> out,
            final TraceabilityReport report
    ) {
        if (report.labelProblems().isEmpty()) {
            return;
        }
        out.add("## Wrong acceptance criteria references (ERROR)");
        out.add("");
        report.labelProblems().forEach(p -> out.add("- " + p));
        out.add("");
    }

    /**
     * Escapes the pipe character to prevent it from breaking
     * Markdown table cells.
     *
     * @param value original cell text
     * @return text with pipe characters escaped
     */
    private static String escape(final String value) {
        return value.replace("|", "\\|");
    }
}
