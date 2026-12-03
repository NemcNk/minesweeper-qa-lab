package model;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Unit tests for the {@link Difficulty} enum.
 *
 * <p>Verifies difficulty titles, board dimensions, bomb counts,
 * time limits and configuration creation for every difficulty level.
 */
@Epic("Game")
@Feature("Game Model")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
public class DifficultyTest {

    /** Verifies that every difficulty level has a non-blank display title.
     *
     * @param difficulty difficulty level to test
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should provide a non-blank title for every difficulty")
    @Story("Difficulty properties")
    @Description(
            "Verifies that every difficulty level provides "
                    + "a non-blank display title."
    )
    void everyDifficultyHasTitle(Difficulty difficulty) {
        assertThat(difficulty.getTitle()).isNotBlank();
    }

    /** Verifies that every difficulty level has a positive board size.
     *
     * @param difficulty difficulty level to test
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should define a positive board size for every difficulty")
    @Story("Difficulty properties")
    @Description(
            "Verifies that every difficulty level defines "
                    + "a positive board size."
    )
    void everyDifficultyHasPositiveSize(Difficulty difficulty) {
        assertThat(difficulty.getSize()).isPositive();
    }

    /** Verifies that every difficulty level has a valid positive
     * bomb count smaller than the total number of board cells.
     *
     * @param difficulty difficulty level to test
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should define a valid bomb count for every difficulty")
    @Story("Difficulty properties")
    @Description(
            "Verifies that every difficulty level has a positive "
                    + "bomb count that is smaller than the total "
                    + "number of board cells."
    )
    void everyDifficultyHasValidMineCount(Difficulty difficulty) {
        assertThat(difficulty.getMines()).isPositive();
        assertThat(difficulty.getMines())
                .isLessThan(difficulty.getSize() * difficulty.getSize());
    }

    /** Verifies that every difficulty level creates a correctly
     * configured game configuration.
     *
     * @param difficulty difficulty level to test
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should create a matching game configuration for every difficulty")
    @Story("Difficulty configuration")
    @Description(
            "Verifies that createConfig() returns a non-null GameConfig "
                    + "with board dimensions and bomb count matching "
                    + "the selected difficulty level."
    )
    void everyDifficultyCreatesConfig(Difficulty difficulty) {
        GameConfig config = difficulty.createConfig();

        assertThat(config).isNotNull();
        assertThat(config.getColumns()).isEqualTo(difficulty.getSize());
        assertThat(config.getRows()).isEqualTo(difficulty.getSize());
        assertThat(config.getTotalBombs()).isEqualTo(difficulty.getMines());
    }

    /** Verifies that each difficulty level returns its expected
     * display title.
     */
    @Test
    @Story("Difficulty titles")
    @DisplayName("Should return the expected title for every difficulty")
    @Description(
            "Verifies the exact display titles for all difficulty levels: "
                    + "Easy, Medium, Hard, Expert and God."
    )
    void testGetTitle() {
        assertEquals("Easy", Difficulty.EASY.getTitle());
        assertEquals("Medium", Difficulty.MEDIUM.getTitle());
        assertEquals("Hard", Difficulty.HARD.getTitle());
        assertEquals("Expert", Difficulty.EXPERT.getTitle());
        assertEquals("God", Difficulty.GOD.getTitle());
    }

    /** Verifies that every difficulty level has a positive time limit.
     *
     * @param difficulty difficulty level to test
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should define a positive time limit for every difficulty")
    @Story("Difficulty time limits")
    @Description(
            "Verifies that every difficulty level defines "
                    + "a positive game time limit in minutes."
    )
    void everyDifficultyHasPositiveTimeLimit(Difficulty difficulty) {
        assertThat(difficulty.getTimeMinutes()).isPositive();
    }

    /** Verifies that every difficulty level has its expected
     * board size, bomb count and time limit.
     *
     * @param difficulty difficulty level to test
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @DisplayName("Should have the expected parameters for every difficulty")
    @Story("Difficulty configuration")
    @Description(
            "Verifies the exact expected board size, bomb count "
                    + "and time limit for every difficulty level."
    )
    void everyDifficultyHasExpectedParameters(Difficulty difficulty) {
        switch (difficulty) {
            case EASY -> {
                assertThat(difficulty.getSize()).isEqualTo(8);
                assertThat(difficulty.getMines()).isEqualTo(10);
                assertThat(difficulty.getTimeMinutes()).isEqualTo(10);
            }
            case MEDIUM -> {
                assertThat(difficulty.getSize()).isEqualTo(12);
                assertThat(difficulty.getMines()).isEqualTo(20);
                assertThat(difficulty.getTimeMinutes()).isEqualTo(20);
            }
            case HARD -> {
                assertThat(difficulty.getSize()).isEqualTo(16);
                assertThat(difficulty.getMines()).isEqualTo(40);
                assertThat(difficulty.getTimeMinutes()).isEqualTo(40);
            }
            case EXPERT -> {
                assertThat(difficulty.getSize()).isEqualTo(20);
                assertThat(difficulty.getMines()).isEqualTo(80);
                assertThat(difficulty.getTimeMinutes()).isEqualTo(80);
            }
            case GOD -> {
                assertThat(difficulty.getSize()).isEqualTo(24);
                assertThat(difficulty.getMines()).isEqualTo(150);
                assertThat(difficulty.getTimeMinutes()).isEqualTo(150);
            }
        }
    }
}


