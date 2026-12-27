package ci.traceability;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Writes the traceability matrix as an Excel workbook.
 *
 * <p>Sheets: Matrix, Tests per requirement, No tests, Tests without REQ
 * and, only if needed, Unknown REQ. Every sheet has a frozen header and
 * a filter.</p>
 */
public final class XlsxWriter {

    /** Width unit of a POI column: 1/256 of a character. */
    private static final int WIDTH_UNIT = 256;

    /** Index of the status column on the Matrix sheet. */
    private static final int MATRIX_STATUS_COLUMN = 11;

    /** Index of the status column on the No tests sheet. */
    private static final int GAPS_STATUS_COLUMN = 4;

    /** Column widths of the Matrix sheet, in characters. */
    private static final int[] MATRIX_WIDTHS =
            {10, 38, 30, 7, 10, 14, 7, 8, 8, 8, 22, 11, 40};

    /** Column widths of the Tests per requirement sheet. */
    private static final int[] TESTS_WIDTHS = {10, 34, 50, 60, 18, 10};

    /** Column widths of the No tests sheet. */
    private static final int[] GAPS_WIDTHS = {10, 40, 10, 7, 11, 60};

    /** Column widths of the Tests without REQ sheet. */
    private static final int[] UNTRACED_WIDTHS = {34, 50, 60, 18, 10};

    /** Column widths of the Unknown REQ sheet. */
    private static final int[] UNKNOWN_WIDTHS = {14, 90};

    /**
     * Zero-based index of the status column in the acceptance criteria sheet.
     */
    private static final int CRITERIA_STATUS_COLUMN = 4;

    /**
     * Column widths of the acceptance criteria worksheet,
     * in the order of its columns.
     */
    private static final int[] CRITERIA_WIDTHS = {10, 8, 10, 7, 11, 34};

    /**
     * Column widths of the manual checks worksheet,
     * in the order of its columns.
     */
    private static final int[] CHECKS_WIDTHS = {10, 8, 16, 14, 80};

    /**
     * Prevents instantiation of this utility class.
     */
    private XlsxWriter() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Writes the matrix to a file.
     *
     * @param file target file
     * @param report matched requirements and tests
     * @throws IOException if the file cannot be written
     */
    public static void write(
            final Path file,
            final TraceabilityReport report
    ) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                OutputStream out = Files.newOutputStream(file)) {

            final Styles styles = new Styles(workbook);

            matrixSheet(workbook, styles, report);
            testsSheet(workbook, styles, report);
            gapsSheet(workbook, styles, report);
            untracedSheet(workbook, styles, report);
            if (!report.unknown().isEmpty()) {
                unknownSheet(workbook, styles, report);
            }
            if (!report.criteria().isEmpty()) {
                criteriaSheet(workbook, styles, report);
                manualChecksSheet(workbook, styles, report);
            }
            workbook.write(out);
        }
    }

    /**
     * Cell styles shared by all sheets of a workbook.
     */
    private static final class Styles {

        /** Style of the header row. */
        private final CellStyle header;

        /** Style of an ordinary body cell. */
        private final CellStyle body;

        /** Body style with a fill colour, per status. */
        private final Map<CoverageStatus, CellStyle> byStatus =
                new EnumMap<>(CoverageStatus.class);

        /**
         * Creates the styles in a workbook.
         *
         * @param workbook workbook that owns the styles
         */
        Styles(final XSSFWorkbook workbook) {
            final Font bold = workbook.createFont();
            bold.setBold(true);
            bold.setColor(IndexedColors.WHITE.getIndex());

            header = workbook.createCellStyle();
            header.setFont(bold);
            header.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            header.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            header.setWrapText(true);
            header.setVerticalAlignment(VerticalAlignment.CENTER);

            body = workbook.createCellStyle();
            body.setWrapText(true);
            body.setVerticalAlignment(VerticalAlignment.TOP);

            byStatus.put(CoverageStatus.PASSED,
                    filled(workbook, IndexedColors.LIGHT_GREEN));
            byStatus.put(CoverageStatus.FAILED,
                    filled(workbook, IndexedColors.ROSE));
            byStatus.put(CoverageStatus.NO_TESTS,
                    filled(workbook, IndexedColors.ROSE));
            byStatus.put(CoverageStatus.SKIPPED,
                    filled(workbook, IndexedColors.LIGHT_YELLOW));
            byStatus.put(CoverageStatus.MANUAL,
                    filled(workbook, IndexedColors.PALE_BLUE));
        }

        /**
         * Creates a body style with a background colour.
         *
         * @param workbook workbook that owns the style
         * @param color background colour
         * @return the style
         */
        private static CellStyle filled(
                final XSSFWorkbook workbook,
                final IndexedColors color
        ) {
            final CellStyle style = workbook.createCellStyle();
            style.setWrapText(true);
            style.setVerticalAlignment(VerticalAlignment.TOP);
            style.setFillForegroundColor(color.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            return style;
        }
    }

    /**
     * Writes the Matrix sheet.
     *
     * @param workbook target workbook
     * @param styles cell styles
     * @param report the report
     */
    private static void matrixSheet(
            final XSSFWorkbook workbook,
            final Styles styles,
            final TraceabilityReport report
    ) {
        final Sheet sheet = workbook.createSheet("Matrix");
        header(sheet, styles, "REQ", "Title", "Epic", "Type", "Priority",
                "Source", "Tests", "Passed", "Failed", "Skipped", "Levels",
                "Status", "Manual verification");

        int rowIndex = 1;
        for (final RequirementCoverage row : report.rows()) {
            final Requirement r = row.requirement();
            final Row line = sheet.createRow(rowIndex++);
            text(line, styles, 0, r.id());
            text(line, styles, 1, r.title());
            text(line, styles, 2, r.epic());
            text(line, styles, 3, r.type());
            text(line, styles, 4, r.priority());
            text(line, styles, 5, r.source());
            number(line, styles, 6, row.total());
            number(line, styles, 7, row.passed());
            number(line, styles, 8, row.failed());
            number(line, styles, 9, row.skipped());
            text(line, styles, 10, String.join(", ", row.levels()));
            status(line, styles, MATRIX_STATUS_COLUMN, row.status());
            text(line, styles, MATRIX_STATUS_COLUMN + 1, row.manualNote());
        }
        finish(sheet, MATRIX_WIDTHS, rowIndex);
    }

    /**
     * Writes the Tests per requirement sheet.
     *
     * @param workbook target workbook
     * @param styles cell styles
     * @param report the report
     */
    private static void testsSheet(
            final XSSFWorkbook workbook,
            final Styles styles,
            final TraceabilityReport report
    ) {
        final Sheet sheet = workbook.createSheet("Tests per requirement");
        header(sheet, styles, "REQ", "Requirement", "Test", "Class.method",
                "Level", "Status");

        int rowIndex = 1;
        for (final RequirementCoverage row : report.rows()) {
            final List<TestResult> tests = row.tests().stream()
                    .sorted(Comparator.comparing(TestResult::fullName))
                    .toList();
            for (final TestResult test : tests) {
                final Row line = sheet.createRow(rowIndex++);
                text(line, styles, 0, row.requirement().id());
                text(line, styles, 1, row.requirement().title());
                text(line, styles, 2, test.name());
                text(line, styles, 3, test.fullName());
                text(line, styles, 4, String.join(", ", test.levels()));
                text(line, styles, 5, test.status());
            }
        }
        finish(sheet, TESTS_WIDTHS, rowIndex);
    }

    /**
     * Writes the No tests sheet.
     *
     * @param workbook target workbook
     * @param styles cell styles
     * @param report the report
     */
    private static void gapsSheet(
            final XSSFWorkbook workbook,
            final Styles styles,
            final TraceabilityReport report
    ) {
        final Sheet sheet = workbook.createSheet("No tests");
        header(sheet, styles, "REQ", "Title", "Priority", "Type", "Status",
                "Note");

        final List<RequirementCoverage> gaps = report
                .withoutAutomatedTests().stream()
                .sorted(Comparator
                        .comparingInt((RequirementCoverage c) ->
                                c.requirement().priorityRank())
                        .thenComparing(c -> c.requirement().id()))
                .toList();

        int rowIndex = 1;
        for (final RequirementCoverage row : gaps) {
            final Requirement r = row.requirement();
            final Row line = sheet.createRow(rowIndex++);
            text(line, styles, 0, r.id());
            text(line, styles, 1, r.title());
            text(line, styles, 2, r.priority());
            text(line, styles, 3, r.type());
            status(line, styles, GAPS_STATUS_COLUMN, row.status());
            text(line, styles, GAPS_STATUS_COLUMN + 1, row.manualNote());
        }
        finish(sheet, GAPS_WIDTHS, rowIndex);
    }

    /**
     * Writes the Tests without REQ sheet.
     *
     * @param workbook target workbook
     * @param styles cell styles
     * @param report the report
     */
    private static void untracedSheet(
            final XSSFWorkbook workbook,
            final Styles styles,
            final TraceabilityReport report
    ) {
        final Sheet sheet = workbook.createSheet("Tests without REQ");
        header(sheet, styles, "Suite", "Test", "Class.method", "Level",
                "Status");

        final List<TestResult> tests = report.untraced().stream()
                .sorted(Comparator.comparing(TestResult::suite)
                        .thenComparing(TestResult::fullName))
                .toList();

        int rowIndex = 1;
        for (final TestResult test : tests) {
            final Row line = sheet.createRow(rowIndex++);
            text(line, styles, 0, test.suite());
            text(line, styles, 1, test.name());
            text(line, styles, 2, test.fullName());
            text(line, styles, 3, String.join(", ", test.levels()));
            text(line, styles, 4, test.status());
        }
        finish(sheet, UNTRACED_WIDTHS, rowIndex);
    }

    /**
     * Writes the Unknown REQ sheet.
     *
     * @param workbook target workbook
     * @param styles cell styles
     * @param report the report
     */
    private static void unknownSheet(
            final XSSFWorkbook workbook,
            final Styles styles,
            final TraceabilityReport report
    ) {
        final Sheet sheet = workbook.createSheet("Unknown REQ");
        header(sheet, styles, "REQ in test", "Tests");

        int rowIndex = 1;
        for (final Map.Entry<String, List<String>> entry
                : new TreeMap<>(report.unknown()).entrySet()) {
            final Row line = sheet.createRow(rowIndex++);
            text(line, styles, 0, entry.getKey());
            text(line, styles, 1, String.join("; ", entry.getValue()));
        }
        finish(sheet, UNKNOWN_WIDTHS, rowIndex);
    }

    /**
     * Creates a worksheet containing acceptance criteria coverage.
     *
     * <p>Each row represents one acceptance criterion and includes
     * its requirement ID, criterion number, priority, automated test
     * count, coverage status, and associated manual check IDs.
     *
     * @param workbook target workbook
     * @param styles cell styles used for formatting
     * @param report traceability report containing criterion coverage data
     */
    private static void criteriaSheet(
            final XSSFWorkbook workbook,
            final Styles styles,
            final TraceabilityReport report
    ) {
        final Sheet sheet = workbook.createSheet("Acceptance criteria");
        header(sheet, styles, "REQ", "AC", "Priority", "Tests", "Status",
                "Manual checks");
        int rowIndex = 1;
        for (final CriterionCoverage row : report.criteria()) {
            final Row line = sheet.createRow(rowIndex++);
            text(line, styles, 0, row.requirement().id());
            text(line, styles, 1, "AC-" + row.number());
            text(line, styles, 2, row.requirement().priority());
            number(line, styles, 3, row.tests().size());
            status(line, styles, CRITERIA_STATUS_COLUMN, row.status());
            text(line, styles, CRITERIA_STATUS_COLUMN + 1, row.checkIds());
        }
        finish(sheet, CRITERIA_WIDTHS, rowIndex);
    }

    /**
     * Creates a worksheet containing manual and exploratory checks.
     *
     * <p>Each row represents one manual check associated with an
     * acceptance criterion and includes its requirement ID,
     * criterion number, check ID, type, and reason.
     *
     * @param workbook target workbook
     * @param styles cell styles used for formatting
     * @param report traceability report containing manual check data
     */
    private static void manualChecksSheet(
            final XSSFWorkbook workbook,
            final Styles styles,
            final TraceabilityReport report
    ) {
        final Sheet sheet = workbook.createSheet("Manual checks");
        header(sheet, styles, "REQ", "AC", "Check ID", "Kind", "Reason");
        int rowIndex = 1;
        for (final CriterionCoverage row : report.criteria()) {
            for (final ManualCriterion check : row.checks()) {
                final Row line = sheet.createRow(rowIndex++);
                text(line, styles, 0, check.requirement());
                text(line, styles, 1, "AC-" + check.number());
                text(line, styles, 2, check.checkId());
                text(line, styles, 3, check.kind());
                text(line, styles, 4, check.reason());
            }
        }
        finish(sheet, CHECKS_WIDTHS, rowIndex);
    }

    /**
     * Creates and formats the header row of a worksheet.
     *
     * <p>Each supplied title is written to a separate cell
     * and assigned the configured header style.
     *
     * @param sheet target worksheet
     * @param styles cell styles containing the header style
     * @param titles column titles in display order
     */
    private static void header(
            final Sheet sheet,
            final Styles styles,
            final String... titles
    ) {
        final Row row = sheet.createRow(0);
        for (int i = 0; i < titles.length; i++) {
            final Cell cell = row.createCell(i);
            cell.setCellValue(titles[i]);
            cell.setCellStyle(styles.header);
        }
    }

    /**
     * Writes a text cell.
     *
     * @param row target row
     * @param styles cell styles
     * @param column column index
     * @param value cell text
     */
    private static void text(
            final Row row,
            final Styles styles,
            final int column,
            final String value
    ) {
        final Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(styles.body);
    }

    /**
     * Writes a numeric cell.
     *
     * @param row target row
     * @param styles cell styles
     * @param column column index
     * @param value cell value
     */
    private static void number(
            final Row row,
            final Styles styles,
            final int column,
            final int value
    ) {
        final Cell cell = row.createCell(column);
        cell.setCellValue(value);
        cell.setCellStyle(styles.body);
    }

    /**
     * Writes a status cell filled with the colour of the status.
     *
     * @param row target row
     * @param styles cell styles
     * @param column column index
     * @param status status to show
     */
    private static void status(
            final Row row,
            final Styles styles,
            final int column,
            final CoverageStatus status
    ) {
        final Cell cell = row.createCell(column);
        cell.setCellValue(status.label());
        cell.setCellStyle(styles.byStatus.get(status));
    }

    /**
     * Sets the column widths, freezes the header and adds a filter.
     *
     * @param sheet target sheet
     * @param widths column widths in characters
     * @param rowCount number of rows written, including the header
     */
    private static void finish(
            final Sheet sheet,
            final int[] widths,
            final int rowCount
    ) {
        for (int i = 0; i < widths.length; i++) {
            sheet.setColumnWidth(i, widths[i] * WIDTH_UNIT);
        }
        sheet.createFreezePane(0, 1);
        sheet.setAutoFilter(new CellRangeAddress(
                0, Math.max(rowCount - 1, 0), 0, widths.length - 1));
    }
}
