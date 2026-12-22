package stats;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link InMemoryStatsRepository#reset()}.
 *
 * <p>Verifies that resetting the in-memory statistics repository
 * clears statistics for all difficulty levels and allows
 * subsequent statistics recording.
 */
@Epic("Game")
@Feature("Statistics")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class InMemoryStatsRepositoryResetTest {

    /** In-memory statistics repository used to verify reset behavior. */
    private final InMemoryStatsRepository repository =
            new InMemoryStatsRepository();

    @TmsLink("REQ-063")
    @TmsLink("REQ-047")
    @Test
    @DisplayName("REQ-047 AC-1, REQ-063 AC-1: Should clear statistics for every difficulty")
    @Story("Statistics reset")
    @Description(
            "Verifies that resetting the repository clears "
                    + "all recorded wins and losses for every "
                    + "available difficulty level."
    )
    void resetClearsEveryDifficulty() {

        repository.recordWin(Difficulty.EASY, 30);
        repository.recordLoss(Difficulty.EASY);
        repository.recordLoss(Difficulty.GOD);

        repository.reset();

        for (Difficulty difficulty : Difficulty.values()) {
            assertThat(repository.get(difficulty))
                    .isEqualTo(DifficultyStats.EMPTY);
        }
    }

    @TmsLink("REQ-047")
    @Test
    @DisplayName("Should allow recording statistics after reset")
    @Story("Statistics reset")
    @Description(
            "Verifies that the repository continues to work "
                    + "after reset and correctly records new wins "
                    + "and completion times."
    )
    void repositoryWorksAfterReset() {

        repository.recordWin(Difficulty.EASY, 10);
        repository.reset();
        repository.recordWin(Difficulty.EASY, 50);

        DifficultyStats easy = repository.get(Difficulty.EASY);

        assertThat(easy.wins()).isEqualTo(1);
        assertThat(easy.bestTimeSeconds().getAsInt()).isEqualTo(50);
    }

    @TmsLink("REQ-047")
    @Test
    @DisplayName("Should not change an empty repository when reset")
    @Story("Statistics reset")
    @Description(
            "Verifies that resetting an empty repository "
                    + "does not introduce or modify any statistics."
    )
    void resetOfAnEmptyRepositoryChangesNothing() {

        repository.reset();

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }
}
