package ui;

import io.qameta.allure.*;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link BoardLayout}.
 *
 * <p>Verifies that the board cell size is correctly configured
 * for each difficulty level, from easy to god.
 *
 * <p>Ensures that higher difficulty levels use smaller cell sizes
 * to accommodate larger and more challenging game boards.
 */
@Epic("Game")
@Feature("Board Layout")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class BoardLayoutTest {

    @TmsLink("REQ-057")
    @Test
    @DisplayName("Should return cell size for easy difficulty")
    @Story("Cell size configuration")
    @Description("Verifies that the cell size for easy difficulty is 36 pixels.")
    void returnsCellSizeForEasyDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.EASY))
                .isEqualTo(36);
    }

    @TmsLink("REQ-057")
    @Test
    @DisplayName("Should return cell size for medium difficulty")
    @Story("Cell size configuration")
    @Description("Verifies that the cell size for medium difficulty is 30 pixels.")
    void returnsCellSizeForMediumDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.MEDIUM))
                .isEqualTo(30);
    }

    @TmsLink("REQ-057")
    @Test
    @DisplayName("Should return cell size for hard difficulty")
    @Story("Cell size configuration")
    @Description("Verifies that the cell size for hard difficulty is 25 pixels.")
    void returnsCellSizeForHardDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.HARD))
                .isEqualTo(25);
    }

    @TmsLink("REQ-057")
    @Test
    @DisplayName("Should return cell size for expert difficulty")
    @Story("Cell size configuration")
    @Description("Verifies that the cell size for expert difficulty is 21 pixels.")
    void returnsCellSizeForExpertDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.EXPERT))
                .isEqualTo(21);
    }

    @TmsLink("REQ-057")
    @Test
    @DisplayName("Should return cell size for god difficulty")
    @Story("Cell size configuration")
    @Description("Verifies that the cell size for god difficulty is 18 pixels.")
    void returnsCellSizeForGodDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.GOD))
                .isEqualTo(18);
    }
}
