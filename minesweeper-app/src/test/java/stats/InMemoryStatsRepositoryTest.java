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

import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link InMemoryStatsRepository}.
 *
 * <p>Verifies statistics retrieval, recording wins and losses,
 * the best completion time tracking, difficulty independence
 * and input validation.
 */
@Epic("Game")
@Feature("Statistics")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class InMemoryStatsRepositoryTest {

    /** In-memory statistics repository used to verify reset behavior. */
    private final InMemoryStatsRepository repository =
            new InMemoryStatsRepository();

    @TmsLink("REQ-039")
    @TmsLink("REQ-049")
    @Test
    @DisplayName("Should return empty statistics for a new repository")
    @Story("Statistics initialization")
    @Description(
            "Verifies that a newly created repository returns "
                    + "empty statistics for a difficulty level "
                    + "without previously recorded results."
    )
    void emptyRepositoryReturnsEmptyStats() {

        assertThat(repository.get(Difficulty.EASY))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    @TmsLink("REQ-040")
    @Test
    @DisplayName("AC-1: Should set best time when recording the first win")
    @Story("Win statistics")
    @Description(
            "Verifies that recording the first win increments "
                    + "the win count, leaves losses unchanged "
                    + "and sets the best completion time."
    )
    void firstWinSetsBestTime() {

        repository.recordWin(Difficulty.EASY, 50);

        DifficultyStats stats = repository.get(Difficulty.EASY);

        assertThat(stats.wins()).isEqualTo(1);
        assertThat(stats.losses()).isZero();
        assertThat(stats.bestTimeSeconds()).isEqualTo(OptionalInt.of(50));
    }

    @TmsLink("REQ-040")
    @Test
    @DisplayName("AC-2: Should update best time only when improved")
    @Story("Best completion time")
    @Description(
            "Verifies that a slower completion time does not replace "
                    + "the current best time, while a faster completion "
                    + "time updates it. All wins are counted."
    )
    void bestTimeUpdatesOnlyWhenImproved() {

        repository.recordWin(Difficulty.EASY, 50);
        repository.recordWin(Difficulty.EASY, 70);   // slower: ignored

        assertThat(repository.get(Difficulty.EASY).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(50));

        repository.recordWin(Difficulty.EASY, 30);   // faster: replaces

        assertThat(repository.get(Difficulty.EASY).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(30));
        assertThat(repository.get(Difficulty.EASY).wins()).isEqualTo(3);
    }

    @TmsLink("REQ-040")
    @Test
    @DisplayName("AC-3: Should preserve best time when completion times are equal")
    @Story("Best completion time")
    @Description(
            "Verifies that recording another win with the same "
                    + "completion time preserves the existing best time."
    )
    void equalTimeKeepsBestTime() {

        repository.recordWin(Difficulty.EASY, 40);
        repository.recordWin(Difficulty.EASY, 40);

        assertThat(repository.get(Difficulty.EASY).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(40));
    }

    @TmsLink("REQ-041")
    @Test
    @DisplayName("Should increment only losses when recording a loss")
    @Story("Loss statistics")
    @Description(
            "Verifies that recording losses increments the loss count "
                    + "without changing the win count or best completion time."
    )
    void lossIncrementsLossesOnly() {

        repository.recordWin(Difficulty.EASY, 40);
        repository.recordLoss(Difficulty.EASY);
        repository.recordLoss(Difficulty.EASY);

        DifficultyStats stats = repository.get(Difficulty.EASY);

        assertThat(stats.wins()).isEqualTo(1);
        assertThat(stats.losses()).isEqualTo(2);
        assertThat(stats.bestTimeSeconds()).isEqualTo(OptionalInt.of(40));
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should leave best time empty when no wins are recorded")
    @Story("Loss statistics")
    @Description(
            "Verifies that recording a loss without any previous wins "
                    + "does not set a best completion time."
    )
    void lossWithoutWinsLeavesBestTimeEmpty() {

        repository.recordLoss(Difficulty.MEDIUM);

        assertThat(repository.get(Difficulty.MEDIUM).bestTimeSeconds())
                .isEmpty();
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("AC-3: Should maintain independent statistics for each difficulty")
    @Story("Difficulty statistics")
    @Description(
            "Verifies that wins and losses recorded for one difficulty "
                    + "do not affect statistics for other difficulty levels."
    )
    void difficultiesAreIndependent() {

        repository.recordWin(Difficulty.EASY, 20);
        repository.recordLoss(Difficulty.HARD);

        assertThat(repository.get(Difficulty.EASY).losses()).isZero();
        assertThat(repository.get(Difficulty.HARD).wins()).isZero();
        assertThat(repository.get(Difficulty.HARD).bestTimeSeconds())
                .isEmpty();
        assertThat(repository.get(Difficulty.MEDIUM))
                .isEqualTo(DifficultyStats.EMPTY);
    }

    @Test
    @DisplayName("Should reject null difficulty")
    @Story("Statistics validation")
    @Description(
            "Verifies that requesting statistics with a null "
                    + "difficulty throws NullPointerException."
    )
    void nullDifficultyIsRejected() {

        assertThatThrownBy(() -> repository.get(null))
                .isInstanceOf(NullPointerException.class);
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should reject negative completion time")
    @Story("Statistics validation")
    @Description(
            "Verifies that recording a win with a negative "
                    + "completion time throws IllegalArgumentException."
    )
    void negativeSecondsAreRejected() {

        assertThatThrownBy(() -> repository.recordWin(Difficulty.EASY, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should not change statistics after rejected win")
    @Story("Statistics validation")
    @Description(
            "Verifies that attempting to record a win with an invalid "
                    + "negative completion time throws an exception "
                    + "without modifying previously recorded statistics."
    )
    void rejectedWinDoesNotChangeStats() {

        repository.recordWin(Difficulty.EASY, 40);

        assertThatThrownBy(() -> repository.recordWin(Difficulty.EASY, -5))
                .isInstanceOf(IllegalArgumentException.class);

        DifficultyStats stats = repository.get(Difficulty.EASY);

        assertThat(stats.wins()).isEqualTo(1);
        assertThat(stats.bestTimeSeconds()).isEqualTo(OptionalInt.of(40));
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should accept zero completion time")
    @Story("Statistics validation")
    @Description(
            "Verifies that zero is accepted as a valid completion time "
                    + "and stored as the best completion time."
    )
    void zeroSecondsIsAccepted() {

        repository.recordWin(Difficulty.EASY, 0);

        assertThat(repository.get(Difficulty.EASY).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(0));
    }
}

