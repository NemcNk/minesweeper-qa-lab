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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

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

    @TmsLink("REQ-001")
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    @Story("Difficulty properties")
    @DisplayName("Should return the expected title for every difficulty")
    @Description(
            "Verifies that every difficulty level returns "
                    + "its exact expected display title."
    )
    void returnsExpectedTitle(Difficulty difficulty) {
        assertThat(difficulty.getTitle())
                .isEqualTo(switch (difficulty) {
                    case EASY -> "Easy";
                    case MEDIUM -> "Medium";
                    case HARD -> "Hard";
                    case EXPERT -> "Expert";
                    case GOD -> "God";
                });
    }

    /** Verifies that every difficulty level creates a correctly
     * configured game configuration.
     *
     * @param difficulty difficulty level to test
     */
    @TmsLink("REQ-001")
    @ParameterizedTest(name = "AC-2: Should create a matching game configuration for every difficulty [{0}]")
    @EnumSource(Difficulty.class)
    @DisplayName("AC-2: Should create a matching game configuration for every difficulty")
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

    @TmsLink("REQ-001")
    @ParameterizedTest(name = "AC-1: Should have valid parameters for every difficulty [{0}]")
    @EnumSource(Difficulty.class)
    @Story("Difficulty configuration")
    @DisplayName("AC-1: Should have valid parameters for every difficulty")
    @Description(
            "Verifies the exact board size, bomb count and time limit "
                    + "for every difficulty level."
    )
    void everyDifficultyHasValidParameters(Difficulty difficulty) {
        int expectedSize;
        int expectedMines;
        int expectedTime;

        switch (difficulty) {
            case EASY -> {
                expectedSize = 8;
                expectedMines = 10;
                expectedTime = 10;
            }
            case MEDIUM -> {
                expectedSize = 12;
                expectedMines = 20;
                expectedTime = 20;
            }
            case HARD -> {
                expectedSize = 16;
                expectedMines = 40;
                expectedTime = 40;
            }
            case EXPERT -> {
                expectedSize = 20;
                expectedMines = 80;
                expectedTime = 80;
            }
            case GOD -> {
                expectedSize = 24;
                expectedMines = 150;
                expectedTime = 150;
            }
            default -> throw new IllegalStateException(
                    "Unexpected difficulty: " + difficulty
            );
        }

        assertThat(difficulty.getSize()).isEqualTo(expectedSize);
        assertThat(difficulty.getMines()).isEqualTo(expectedMines);
        assertThat(difficulty.getTimeMinutes()).isEqualTo(expectedTime);
    }

    /** Verifies that every difficulty level has its expected
     * board size, bomb count and time limit.
     *
     * @param difficulty difficulty level to test
     */
    @TmsLink("REQ-001")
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

    @TmsLink("REQ-001")
    @org.junit.jupiter.api.Test
    @DisplayName("AC-3: Should offer exactly five levels in the order of the SRS")
    void offersFiveLevelsInOrder() {
        assertThat(Difficulty.values()).containsExactly(
                Difficulty.EASY, Difficulty.MEDIUM, Difficulty.HARD,
                Difficulty.EXPERT, Difficulty.GOD);
    }
}
