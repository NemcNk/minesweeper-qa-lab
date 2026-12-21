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
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link XlsxWriter}.
 *
 * <p>Verifies the sheets and cells of the Excel matrix.
 */
@Epic("QA Infrastructure")
@Feature("Traceability Matrix")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class XlsxWriterTest {

    /** Folder for the files created by a test. */
    @TempDir
    Path directory;

    /**
     * Writes the matrix for the sample SRS and opens it again.
     *
     * @param tests tests of the run
     * @return the written workbook
     * @throws IOException if the file cannot be written or read
     */
    private XSSFWorkbook written(final List<TestResult> tests)
            throws IOException {
        final TraceabilityReport report = TraceabilityBuilder.build(
                SrsParser.parse(TraceabilityFixtures.SRS),
                tests,
                Map.of("REQ-003", "Checked by review")
        );
        final Path file = directory.resolve("matrix.xlsx");
        XlsxWriter.write(file, report);
        try (InputStream in = Files.newInputStream(file)) {
            return new XSSFWorkbook(in);
        }
    }

    /**
     * Lists the names of all sheets.
     *
     * @param workbook workbook to inspect
     * @return sheet names in order
     */
    private static List<String> sheetNames(final XSSFWorkbook workbook) {
        final List<String> names = new ArrayList<>();
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            names.add(workbook.getSheetName(i));
        }
        return names;
    }

    /** Verifies the sheets of a matrix without unknown requirements.
     *
     * @throws IOException if the file cannot be written or read
     */
    @Test
    @Story("Excel")
    @DisplayName("Should write the four standard sheets")
    @Description(
            "Verifies the names of the sheets when no test points "
                    + "to an unknown requirement."
    )
    void shouldWriteStandardSheets() throws IOException {
        try (XSSFWorkbook workbook = written(List.of())) {
            assertThat(sheetNames(workbook)).containsExactly(
                    "Matrix", "Tests per requirement", "No tests",
                    "Tests without REQ");
        }
    }

    /** Verifies the header and a row of the Matrix sheet.
     *
     * @throws IOException if the file cannot be written or read
     */
    @Test
    @Story("Excel")
    @DisplayName("Should write the header and the rows of the matrix")
    @Description(
            "Verifies the header, the values and the status "
                    + "of a covered requirement."
    )
    void shouldWriteMatrixRows() throws IOException {
        try (XSSFWorkbook workbook = written(List.of(
                TraceabilityFixtures.test("a", "passed",
                        List.of("Unit", "UI"), "REQ-001")))) {
            final Sheet sheet = workbook.getSheet("Matrix");

            assertThat(sheet.getRow(0).getCell(0).getStringCellValue())
                    .isEqualTo("REQ");
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue())
                    .isEqualTo("REQ-001");
            assertThat(sheet.getRow(1).getCell(1).getStringCellValue())
                    .isEqualTo("Difficulty levels");
            assertThat(sheet.getRow(1).getCell(6).getNumericCellValue())
                    .isEqualTo(1.0);
            assertThat(sheet.getRow(1).getCell(10).getStringCellValue())
                    .isEqualTo("Unit, UI");
            assertThat(sheet.getRow(1).getCell(11).getStringCellValue())
                    .isEqualTo("Passed");
            assertThat(sheet.getLastRowNum()).isEqualTo(3);
        }
    }

    /** Verifies the sheet of requirements without automated tests.
     *
     * @throws IOException if the file cannot be written or read
     */
    @Test
    @Story("Excel")
    @DisplayName("Should list requirements without tests by priority")
    @Description(
            "Verifies that the No tests sheet lists the requirements "
                    + "ordered by priority with status and note."
    )
    void shouldListRequirementsWithoutTests() throws IOException {
        try (XSSFWorkbook workbook = written(List.of())) {
            final Sheet sheet = workbook.getSheet("No tests");

            assertThat(sheet.getRow(1).getCell(0).getStringCellValue())
                    .isEqualTo("REQ-001");
            assertThat(sheet.getRow(1).getCell(4).getStringCellValue())
                    .isEqualTo("No tests");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue())
                    .isEqualTo("REQ-003");
            assertThat(sheet.getRow(3).getCell(4).getStringCellValue())
                    .isEqualTo("Manual");
            assertThat(sheet.getRow(3).getCell(5).getStringCellValue())
                    .isEqualTo("Checked by review");
        }
    }

    /** Verifies the sheet of tests per requirement.
     *
     * @throws IOException if the file cannot be written or read
     */
    @Test
    @Story("Excel")
    @DisplayName("Should list every test of a requirement")
    @Description(
            "Verifies the rows of the Tests per requirement sheet."
    )
    void shouldListTestsPerRequirement() throws IOException {
        try (XSSFWorkbook workbook = written(List.of(
                TraceabilityFixtures.test("a", "failed",
                        List.of("UI"), "REQ-001")))) {
            final Sheet sheet = workbook.getSheet("Tests per requirement");

            assertThat(sheet.getRow(1).getCell(0).getStringCellValue())
                    .isEqualTo("REQ-001");
            assertThat(sheet.getRow(1).getCell(3).getStringCellValue())
                    .isEqualTo("core.SampleTest.a");
            assertThat(sheet.getRow(1).getCell(5).getStringCellValue())
                    .isEqualTo("failed");
        }
    }

    /** Verifies the sheet of tests without a requirement link.
     *
     * @throws IOException if the file cannot be written or read
     */
    @Test
    @Story("Excel")
    @DisplayName("Should list tests without a requirement")
    @Description(
            "Verifies that a test without a link appears "
                    + "on the Tests without REQ sheet."
    )
    void shouldListUntracedTests() throws IOException {
        try (XSSFWorkbook workbook = written(List.of(
                TraceabilityFixtures.test("c", "passed", List.of())))) {
            final Sheet sheet = workbook.getSheet("Tests without REQ");

            assertThat(sheet.getRow(1).getCell(1).getStringCellValue())
                    .isEqualTo("c");
        }
    }

    /** Verifies the extra sheet for unknown requirements.
     *
     * @throws IOException if the file cannot be written or read
     */
    @Test
    @Story("Excel")
    @DisplayName("Should add a sheet for unknown requirements")
    @Description(
            "Verifies that the Unknown REQ sheet appears only when "
                    + "a test points to a missing requirement."
    )
    void shouldAddSheetForUnknownRequirements() throws IOException {
        try (XSSFWorkbook workbook = written(List.of(
                TraceabilityFixtures.test("a", "passed",
                        List.of(), "REQ-999")))) {
            assertThat(sheetNames(workbook)).contains("Unknown REQ");
            assertThat(workbook.getSheet("Unknown REQ").getRow(1)
                    .getCell(0).getStringCellValue())
                    .isEqualTo("REQ-999");
        }
    }
}
