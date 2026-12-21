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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link ManualVerification}.
 *
 * <p>Verifies reading of the file with manually verified requirements.
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class ManualVerificationTest {

    /** Folder for the files created by a test. */
    @TempDir
    Path directory;

    /** Verifies that requirements and notes are read.
     *
     * @throws IOException if the test file cannot be written
     */
    @Test
    @Story("Manual verification")
    @DisplayName("Should read requirements and notes")
    @Description(
            "Verifies that a JSON object is read into a map "
                    + "from requirement ID to note."
    )
    void shouldReadRequirementsAndNotes() throws IOException {
        final Path file = Files.writeString(
                directory.resolve("manual.json"),
                "{\"REQ-060\": \"Измерение вручную\"}",
                StandardCharsets.UTF_8
        );

        final Map<String, String> manual = ManualVerification.load(file);

        assertThat(manual).containsEntry("REQ-060", "Измерение вручную");
    }

    /** Verifies that a missing file means no manual verification.
     *
     * @throws IOException if the file cannot be read
     */
    @Test
    @Story("Manual verification")
    @DisplayName("Should return nothing for a missing file")
    @Description(
            "Verifies that a null path and a path that does not exist "
                    + "both give an empty map."
    )
    void shouldReturnNothingForMissingFile() throws IOException {
        assertThat(ManualVerification.load(null)).isEmpty();
        assertThat(ManualVerification.load(directory.resolve("none.json")))
                .isEmpty();
    }

    /** Verifies that damaged JSON is an error.
     *
     * @throws IOException if the test file cannot be written
     */
    @Test
    @Story("Manual verification")
    @DisplayName("Should fail on a damaged file")
    @Description(
            "Verifies that an existing file with invalid JSON "
                    + "is reported as an IOException."
    )
    void shouldFailOnDamagedFile() throws IOException {
        final Path file = Files.writeString(
                directory.resolve("manual.json"), "{oops",
                StandardCharsets.UTF_8);

        assertThatThrownBy(() -> ManualVerification.load(file))
                .isInstanceOf(IOException.class);
    }
}
