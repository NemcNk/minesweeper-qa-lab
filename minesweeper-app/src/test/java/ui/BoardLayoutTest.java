package ui;

import io.qameta.allure.*;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for BoardLayout.
 */
@Epic("Game")
@Feature("Board Layout")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class BoardLayoutTest {

    @Test
    @DisplayName("Should return cell size for easy difficulty")
    @Story("Cell size configuration")
    void returnsCellSizeForEasyDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.EASY))
                .isEqualTo(36);
    }

    @Test
    @DisplayName("Should return cell size for medium difficulty")
    @Story("Cell size configuration")
    void returnsCellSizeForMediumDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.MEDIUM))
                .isEqualTo(30);
    }

    @Test
    @DisplayName("Should return cell size for hard difficulty")
    @Story("Cell size configuration")
    void returnsCellSizeForHardDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.HARD))
                .isEqualTo(25);
    }

    @Test
    @DisplayName("Should return cell size for expert difficulty")
    @Story("Cell size configuration")
    void returnsCellSizeForExpertDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.EXPERT))
                .isEqualTo(21);
    }

    @Test
    @DisplayName("Should return cell size for god difficulty")
    @Story("Cell size configuration")
    void returnsCellSizeForGodDifficulty() {

        assertThat(BoardLayout.cellSize(Difficulty.GOD))
                .isEqualTo(18);
    }
}
