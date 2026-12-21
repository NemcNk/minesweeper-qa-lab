package ci.traceability;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Test data for the traceability matrix tests.
 *
 * <p>This class is part of test infrastructure and does not
 * represent independent test scenarios.</p>
 */
final class TraceabilityFixtures {

    /** A small SRS with three requirements of different priority. */
    static final String SRS = """
            # Software Requirements Specification

            Text before the first requirement is ignored.

            #### REQ-001 · Difficulty levels

            **ID:** REQ-001
            **Epic:** EPIC-01 Game session
            **Feature:** Difficulty levels
            **Type:** BR
            **Priority:** High
            **Source:** UR-01

            **Requirement:** The game shall offer five levels.

            #### REQ-002 · Pause

            **ID:** REQ-002
            **Epic:** EPIC-03 Gameplay
            **Type:** FR
            **Priority:** Medium
            **Source:** UR-05

            #### REQ-003 · Stability

            **Epic:** EPIC-07 Reliability
            **Type:** NFR
            **Priority:** Low
            """;

    /**
     * Prevents instantiation of this utility class.
     */
    private TraceabilityFixtures() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Writes an Allure result file.
     *
     * @param directory folder of the file
     * @param historyId history ID, empty for none
     * @param name display name of the test
     * @param status Allure status
     * @param stop stop time
     * @param tags values of the {@code tag} labels
     * @param tmsLinks names of the {@code tms} links
     * @return the written file
     * @throws IOException if the file cannot be written
     */
    static Path result(
            final Path directory,
            final String historyId,
            final String name,
            final String status,
            final long stop,
            final List<String> tags,
            final List<String> tmsLinks
    ) throws IOException {
        final String labels = tags.stream()
                .map(t -> "{\"name\":\"tag\",\"value\":\"" + t + "\"}")
                .collect(Collectors.joining(","));
        final String links = tmsLinks.stream()
                .map(l -> "{\"name\":\"" + l
                        + "\",\"url\":\"https://x/" + l
                        + "\",\"type\":\"tms\"}")
                .collect(Collectors.joining(","));
        final String history = historyId.isEmpty()
                ? "" : "\"historyId\":\"" + historyId + "\",";
        final String json = "{" + history
                + "\"name\":\"" + name + "\","
                + "\"fullName\":\"core.SampleTest." + name + "\","
                + "\"status\":\"" + status + "\","
                + "\"stop\":" + stop + ","
                + "\"labels\":[" + labels
                + (labels.isEmpty() ? "" : ",")
                + "{\"name\":\"suite\",\"value\":\"core.SampleTest\"}],"
                + "\"links\":[" + links + "]}";
        Files.createDirectories(directory);
        final Path file = directory.resolve(
                name.replace(' ', '_') + "-" + stop + "-result.json");
        return Files.writeString(file, json, StandardCharsets.UTF_8);
    }

    /**
     * Creates a test result.
     *
     * @param name display name, also used for the class and method name
     * @param status Allure status
     * @param levels test levels
     * @param requirements requirement IDs
     * @return the test result
     */
    static TestResult test(
            final String name,
            final String status,
            final List<String> levels,
            final String... requirements
    ) {
        return new TestResult(
                name,
                "core.SampleTest." + name,
                status,
                "core.SampleTest",
                levels,
                List.of(requirements),
                List.of(),
                0L
        );
    }
}
