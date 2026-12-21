package ci.traceability;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link SrsParser} and {@link Requirement}.
 *
 * <p>Verifies reading of requirement headings and fields
 * from the SRS and ranking of priorities.
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class SrsParserTest {

    /** Folder for the files created by a test. */
    @TempDir
    Path directory;

    /** Verifies that IDs, titles and fields of a requirement are read.*/
    @Test
    @Story("SRS parsing")
    @DisplayName("Should read the ID, title and fields of a requirement")
    @Description(
            "Verifies that the heading and the Epic, Type, Priority "
                    + "and Source fields are extracted."
    )
    void shouldReadFieldsOfRequirement() {
        final List<Requirement> requirements =
                SrsParser.parse(TraceabilityFixtures.SRS);

        assertThat(requirements.get(0))
                .isEqualTo(new Requirement(
                        "REQ-001", "Difficulty levels",
                        "EPIC-01 Game session", "BR", "High", "UR-01"));
    }

    /** Verifies that the order of the document is kept.*/
    @Test
    @Story("SRS parsing")
    @DisplayName("Should keep the order of the document")
    @Description(
            "Verifies that requirements are returned in the order "
                    + "of the document and text before the first "
                    + "requirement is ignored."
    )
    void shouldKeepOrderOfDocument() {
        final List<Requirement> requirements =
                SrsParser.parse(TraceabilityFixtures.SRS);

        assertThat(requirements.stream().map(Requirement::id).toList())
                .containsExactly("REQ-001", "REQ-002", "REQ-003");
    }

    /** Verifies that absent fields become empty strings.*/
    @Test
    @Story("SRS parsing")
    @DisplayName("Should use empty strings for absent fields")
    @Description(
            "Verifies that a requirement without a Source field "
                    + "gets an empty source."
    )
    void shouldUseEmptyStringForAbsentField() {
        final List<Requirement> requirements =
                SrsParser.parse(TraceabilityFixtures.SRS);

        assertThat(requirements.get(2).source()).isEmpty();
        assertThat(requirements.get(2).priority()).isEqualTo("Low");
    }

    /** Verifies that a text without requirements gives an empty list.*/
    @Test
    @Story("SRS parsing")
    @DisplayName("Should return nothing when there are no requirements")
    @Description(
            "Verifies that a document without requirement headings "
                    + "produces an empty list."
    )
    void shouldReturnNothingWithoutRequirements() {
        assertThat(SrsParser.parse("# Title\n\nSome text.\n")).isEmpty();
    }

    /** Verifies that Windows line endings are handled.*/
    @Test
    @Story("SRS parsing")
    @DisplayName("Should read a document with Windows line endings")
    @Description(
            "Verifies that fields are read without a trailing "
                    + "carriage return."
    )
    void shouldReadWindowsLineEndings() {
        final String text = TraceabilityFixtures.SRS.replace("\n", "\r\n");

        final List<Requirement> requirements = SrsParser.parse(text);

        assertThat(requirements.get(0).priority()).isEqualTo("High");
        assertThat(requirements.get(0).title())
                .isEqualTo("Difficulty levels");
    }

    /** Verifies that a Russian document is read from a file.
     *
     * @throws IOException if the test file cannot be written
     */
    @Test
    @Story("SRS parsing")
    @DisplayName("Should read a UTF-8 file with a Russian title")
    @Description(
            "Verifies that the file is read as UTF-8 and a Cyrillic "
                    + "title is kept."
    )
    void shouldReadUtf8File() throws IOException {
        final Path file = Files.writeString(
                directory.resolve("srs.md"),
                "#### REQ-010 · Безопасный первый ход\n\n"
                        + "**Priority:** High\n",
                StandardCharsets.UTF_8
        );

        final List<Requirement> requirements = SrsParser.parse(file);

        assertThat(requirements.get(0).title())
                .isEqualTo("Безопасный первый ход");
    }

    /** Verifies the ranking of priorities.*/
    @Test
    @Story("Priority")
    @DisplayName("Should rank High before Medium before Low")
    @Description(
            "Verifies that a smaller rank means a more important "
                    + "priority and an unknown priority ranks last."
    )
    void shouldRankPriorities() {
        assertThat(requirement("High").priorityRank()).isEqualTo(0);
        assertThat(requirement("Medium").priorityRank()).isEqualTo(1);
        assertThat(requirement("Low").priorityRank()).isEqualTo(2);
        assertThat(requirement("").priorityRank())
                .isEqualTo(Requirement.RANK_UNKNOWN);
    }

    /**
     * Creates a requirement with a given priority.
     *
     * @param priority priority of the requirement
     * @return the requirement
     */
    private static Requirement requirement(final String priority) {
        return new Requirement("REQ-001", "t", "e", "FR", priority, "s");
    }
}
