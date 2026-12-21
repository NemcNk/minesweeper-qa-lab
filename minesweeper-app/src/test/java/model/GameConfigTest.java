package model;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link GameConfig}.
 *
 * <p>Verifies configuration initialization, dimension validation,
 * bomb count constraints, large board dimensions and compatibility
 * with all available difficulty levels.
 */
@Epic("Game")
@Feature("Game Model")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class GameConfigTest {

    /** Verifies that the configuration preserves the supplied values.
     */
    @Test
    @Story("Configuration initialization")
    @DisplayName("Should preserve the supplied configuration values")
    @Description(
            "Verifies that GameConfig correctly stores and returns "
                    + "the specified number of columns, rows and bombs."
    )
    void keepsValues() {

        GameConfig config = new GameConfig(8, 6, 10);

        assertThat(config.getColumns()).isEqualTo(8);
        assertThat(config.getRows()).isEqualTo(6);
        assertThat(config.getTotalBombs()).isEqualTo(10);
    }

    /** Verifies that zero and negative board dimensions are rejected
     * by the dimension validation rather than bomb count validation.
     *
     * @param columns number of columns
     * @param rows number of rows
     */
    @ParameterizedTest
    @CsvSource({
            "0, 5",
            "5, 0",
            "-1, 5",
            "5, -1"
    })
    @DisplayName("Should reject zero and negative board dimensions")
    @Story("Dimension validation")
    @Description(
            "Verifies that GameConfig rejects configurations "
                    + "with zero or negative column or row dimensions. "
                    + "The test covers both dimensions independently."
    )
    void rejectsInvalidDimensions(int columns, int rows) {

        assertThatThrownBy(() ->
                new GameConfig(columns, rows, 0)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Board dimensions must be positive");
    }


    /** Verifies that a bomb count equal to the total number
     * of board cells is rejected.
     *
     * @param columns number of columns
     * @param rows number of rows
     * @param bombs number of bombs
     */
    @TmsLink("REQ-009")
    @ParameterizedTest
    @CsvSource({
            "3, 3, 9",
            "2, 2, 4",
            "1, 1, 1"
    })
    @DisplayName("Should reject a bomb count equal to the cell count")
    @Story("Bomb count validation")
    @Description(
            "Verifies that GameConfig rejects configurations "
                    + "where the bomb count equals the total "
                    + "number of board cells."
    )
    void rejectsBombCountEqualToCellCount(
            int columns,
            int rows,
            int bombs
    ) {
        assertThatThrownBy(() ->
                new GameConfig(columns, rows, bombs)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    /** Verifies that negative bomb counts are rejected.
     */
    @Test
    @Story("Bomb count validation")
    @DisplayName("Should reject a negative bomb count")
    @Description(
            "Verifies that GameConfig throws "
                    + "IllegalArgumentException when a negative "
                    + "bomb count is provided."
    )
    void rejectsNegativeBombCount() {
        assertThatThrownBy(() ->
                new GameConfig(3, 3, -1)
        ).isInstanceOf(IllegalArgumentException.class);
    }

    /** Verifies that a configuration with zero bombs is accepted.
     */
    @Test
    @Story("Bomb count boundaries")
    @DisplayName("Should accept a configuration with zero bombs")
    @Description(
            "Verifies that GameConfig accepts a valid board "
                    + "configuration containing zero bombs."
    )
    void acceptsZeroBombs() {
        assertThatCode(() ->
                new GameConfig(3, 3, 0)
        ).doesNotThrowAnyException();
    }

    /** Verifies that the maximum bomb count allowed by
     * the configuration is accepted.
     */
    @TmsLink("REQ-009")
    @Test
    @Story("Bomb count boundaries")
    @DisplayName("Should accept the maximum allowed bomb count")
    @Description(
            "Verifies that GameConfig accepts a configuration "
                    + "where the bomb count is one less than "
                    + "the total number of board cells."
    )
    void acceptsMaximumBombCountAllowedByConfig() {
        assertThatCode(() ->
                new GameConfig(3, 3, 8)
        ).doesNotThrowAnyException();
    }

    /** Verifies that large board dimensions are handled
     * without integer overflow.
     */
    @Test
    @Story("Large board configuration")
    @DisplayName("Should handle large board dimensions without integer overflow")
    @Description(
            "Verifies that GameConfig correctly handles "
                    + "large board dimensions without integer "
                    + "overflow during validation."
    )
    void handlesLargeCellCountWithoutIntegerOverflow() {
        assertThatCode(() ->
                new GameConfig(50_000, 50_000, Integer.MAX_VALUE)
        ).doesNotThrowAnyException();
    }

    /** Verifies that every difficulty level produces
     * a valid game configuration.
     *
     * @param difficulty difficulty level to test
     */
    @TmsLink("REQ-001")
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should create a valid configuration for every difficulty")
    @Story("Difficulty configuration")
    @Description(
            "Verifies that configurations created for every "
                    + "difficulty level have the expected board "
                    + "dimensions and total bomb count."
    )
    void createsValidConfigForEveryDifficulty(Difficulty difficulty) {
        GameConfig config = difficulty.createConfig();

        assertThat(config.getColumns()).isEqualTo(difficulty.getSize());
        assertThat(config.getRows()).isEqualTo(difficulty.getSize());
        assertThat(config.getTotalBombs()).isEqualTo(difficulty.getMines());
    }
}

