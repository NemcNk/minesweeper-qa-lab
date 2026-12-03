package core;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static core.TestBoards.at;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link Matrix}.
 *
 * <p>Verifies matrix initialization, value assignment,
 * coordinate access, boundary validation and null handling.
 */
@Epic("Game")
@Feature("Core Engine")
@Severity(SeverityLevel.CRITICAL)
@Tag("Unit")
class MatrixTest {

    private final BoardGeometry geometry = new BoardGeometry(4, 2);

    /** Verifies that every matrix cell is initialized
     * with the supplied default value.
     */
    @Test
    @Story("Matrix initialization")
    @DisplayName("Should initialize every cell with the default value")
    @Description(
            "Verifies that all cells in a newly created matrix "
                    + "contain the default value provided by the supplier."
    )
    void fillsEveryCellWithDefaultValue() {

        Matrix<String> matrix = new Matrix<>(geometry, () -> "x");

        for (var coord : geometry.getAllCoords()) {
            assertThat(matrix.get(coord)).isEqualTo("x");
        }
    }

    /** Verifies that the supplier is invoked exactly once
     * for every matrix cell during initialization.
     */
    @Test
    @Story("Matrix initialization")
    @DisplayName("Should invoke the value supplier exactly once per cell")
    @Description(
            "Verifies that the value supplier is called exactly "
                    + "once for each cell when the matrix is initialized."
    )
    void asksSupplierOncePerCell() {

        AtomicInteger calls = new AtomicInteger();

        new Matrix<>(geometry, calls::incrementAndGet);

        assertThat(calls.get()).isEqualTo(8);
    }

    /** Verifies that changing a cell does not affect other cells.
     */
    @Test
    @Story("Matrix value access")
    @DisplayName("Should change only the value of the specified cell")
    @Description(
            "Verifies that assigning a new value to one coordinate "
                    + "changes only that cell while all other cells "
                    + "retain their initial values."
    )
    void setChangesOnlyTheGivenCell() {

        Matrix<Integer> matrix = new Matrix<>(geometry, () -> 0);

        matrix.set(at(2, 1), 7);

        assertThat(matrix.get(at(2, 1))).isEqualTo(7);
        assertThat(matrix.get(at(1, 0))).isZero();
        assertThat(matrix.get(at(2, 0))).isZero();
        assertThat(matrix.get(at(1, 1))).isZero();
    }

    /** Verifies correct cell addressing by column and row
     * on a non-square board.
     */
    @Test
    @Story("Matrix coordinate access")
    @DisplayName("Should address cells correctly by column and row")
    @Description(
            "Verifies that matrix cells are correctly addressed "
                    + "by column and row on a non-square board, "
                    + "including boundary coordinates."
    )
    void addressesCellsByColumnAndRowOnNonSquareBoard() {

        Matrix<String> matrix = new Matrix<>(geometry, () -> "-");

        matrix.set(at(3, 1), "last");
        matrix.set(at(0, 0), "first");

        assertThat(matrix.get(at(3, 1))).isEqualTo("last");
        assertThat(matrix.get(at(0, 0))).isEqualTo("first");
    }

    /** Verifies that reading cells outside the board boundaries
     * or using null coordinates is rejected.
     */
    @Test
    @Story("Matrix boundary validation")
    @DisplayName("Should reject reading cells outside the board")
    @Description(
            "Verifies that reading cells with coordinates outside "
                    + "the board boundaries or null coordinates "
                    + "throws IndexOutOfBoundsException."
    )
    void readingOutsideBoardThrows() {

        Matrix<String> matrix = new Matrix<>(geometry, () -> "x");

        assertThatThrownBy(() -> matrix.get(at(4, 0)))
                .isInstanceOf(IndexOutOfBoundsException.class);

        assertThatThrownBy(() -> matrix.get(at(0, 2)))
                .isInstanceOf(IndexOutOfBoundsException.class);

        assertThatThrownBy(() -> matrix.get(at(-1, 0)))
                .isInstanceOf(IndexOutOfBoundsException.class);

        assertThatThrownBy(() -> matrix.get(null))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    /** Verifies that writing outside the board boundaries
     * throws the expected exception with the exact message.
     */
    @Test
    @Story("Matrix boundary validation")
    @DisplayName("Should reject writing outside the board with the expected exception")
    @Description(
            "Verifies that writing to a coordinate outside the board "
                    + "throws exactly IndexOutOfBoundsException "
                    + "with the message 'Coordinate outside board'."
    )
    void writingOutsideBoardThrows() {

        Matrix<String> matrix = new Matrix<>(geometry, () -> "x");

        assertThatThrownBy(() -> matrix.set(at(4, 0), "y"))
                .isExactlyInstanceOf(IndexOutOfBoundsException.class)
                .hasMessage("Coordinate outside board");
    }

    /** Verifies that null values cannot be assigned to matrix cells.
     */
    @Test
    @Story("Matrix input validation")
    @DisplayName("Should reject null values assigned to matrix cells")
    @Description(
            "Verifies that attempting to assign null to a matrix cell "
                    + "throws NullPointerException."
    )
    void nullValuesAreRejected() {

        Matrix<String> matrix = new Matrix<>(geometry, () -> "x");

        assertThatThrownBy(() -> matrix.set(at(0, 0), null))
                .isInstanceOf(NullPointerException.class);
    }

    /** Verifies that the matrix constructor rejects null arguments
     * and suppliers returning null.
     */
    @Test
    @Story("Matrix input validation")
    @DisplayName("Should reject null constructor arguments and null supplier values")
    @Description(
            "Verifies that the matrix constructor rejects a null "
                    + "BoardGeometry, a null supplier and a supplier "
                    + "that returns null."
    )
    void nullArgumentsInConstructorAreRejected() {

        assertThatThrownBy(() -> new Matrix<String>(null, () -> "x"))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new Matrix<String>(geometry, null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new Matrix<String>(geometry, () -> null))
                .isInstanceOf(NullPointerException.class);
    }
}
