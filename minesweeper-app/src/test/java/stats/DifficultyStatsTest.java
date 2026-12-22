package stats;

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

import java.util.OptionalInt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link DifficultyStats}.
 *
 * <p>Verifies statistics aggregation, immutable updates,
 * the best completion time tracking and input validation.
 */
@Epic("Game")
@Feature("Statistics")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class DifficultyStatsTest {

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should have no results when statistics are empty")
    @Story("Statistics initialization")
    @Description(
            "Verifies that empty difficulty statistics contain "
                    + "no wins, losses or best completion time."
    )
    void emptyHasNoResults() {

        assertThat(DifficultyStats.EMPTY.wins()).isZero();
        assertThat(DifficultyStats.EMPTY.losses()).isZero();
        assertThat(DifficultyStats.EMPTY.bestTimeSeconds()).isEmpty();
    }

    @Test
    @DisplayName("Should prevent wins counter overflow")
    @Story("Statistics overflow protection")
    @Description(
            "Verifies that recording another win when the wins "
                    + "counter reaches Integer.MAX_VALUE does not "
                    + "cause integer overflow."
    )
    void winsCounterDoesNotOverflow() {

        DifficultyStats stats = new DifficultyStats(
                Integer.MAX_VALUE,
                0,
                OptionalInt.of(30)
        );

        DifficultyStats updated = stats.withWin(20);

        assertThat(updated.wins())
                .isEqualTo(Integer.MAX_VALUE);

        assertThat(updated.bestTimeSeconds())
                .isEqualTo(OptionalInt.of(20));
    }

    @TmsLink("REQ-040")
    @Test
    @DisplayName("Should keep the fastest completion time")
    @Story("Best completion time")
    @Description(
            "Verifies that recording multiple wins increments "
                    + "the win count and preserves the fastest "
                    + "completion time."
    )
    void withWinKeepsFasterTime() {

        DifficultyStats stats = DifficultyStats.EMPTY
                .withWin(50)
                .withWin(70)
                .withWin(30);

        assertThat(stats.wins()).isEqualTo(3);
        assertThat(stats.bestTimeSeconds()).isEqualTo(OptionalInt.of(30));
    }

    @TmsLink("REQ-041")
    @Test
    @DisplayName("Should change only losses when recording a loss")
    @Story("Statistics updates")
    @Description(
            "Verifies that recording a loss increments only "
                    + "the loss count while preserving wins "
                    + "and the best completion time."
    )
    void withLossChangesOnlyLosses() {

        DifficultyStats stats = DifficultyStats.EMPTY.withWin(40).withLoss();

        assertThat(stats.wins()).isEqualTo(1);
        assertThat(stats.losses()).isEqualTo(1);
        assertThat(stats.bestTimeSeconds()).isEqualTo(OptionalInt.of(40));
    }

    @Test
    @DisplayName("Should not modify original statistics when recording a win")
    @Story("Statistics immutability")
    @Description(
            "Verifies that recording a win returns updated statistics "
                    + "without modifying the original immutable instance."
    )
    void withWinDoesNotModifyOriginal() {

        DifficultyStats original = DifficultyStats.EMPTY;

        original.withWin(10);

        assertThat(original).isEqualTo(DifficultyStats.EMPTY);
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should reject negative completion time")
    @Story("Statistics validation")
    @Description(
            "Verifies that attempting to record a win with "
                    + "a negative completion time throws "
                    + "IllegalArgumentException."
    )
    void negativeSecondsAreRejected() {

        assertThatThrownBy(() -> DifficultyStats.EMPTY.withWin(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("Should accept zero completion time")
    @Story("Statistics validation")
    @Description(
            "Verifies that zero is accepted as a valid completion "
                    + "time and stored as the best completion time."
    )
    void zeroSecondsIsAccepted() {

        assertThat(DifficultyStats.EMPTY.withWin(0).bestTimeSeconds())
                .isEqualTo(OptionalInt.of(0));
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("AC-1: Should reject invalid constructor arguments")
    @Story("Statistics validation")
    @Description(
            "Verifies that the DifficultyStats constructor rejects "
                    + "negative win counts, negative loss counts "
                    + "and negative best completion times."
    )
    void constructorRejectsInvalidValues() {

        assertThatThrownBy(() ->
                new DifficultyStats(-1, 0, OptionalInt.empty()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() ->
                new DifficultyStats(0, -1, OptionalInt.empty()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() ->
                new DifficultyStats(0, 0, OptionalInt.of(-5)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Should not overflow losses counter at Integer.MAX_VALUE")
    @Story("Statistics overflow protection")
    @Description(
            "Verifies that recording another loss when the losses "
                    + "counter is already Integer.MAX_VALUE keeps "
                    + "the counter unchanged."
    )
    void withLossDoesNotOverflowAtMaxValue() {

        DifficultyStats stats = new DifficultyStats(
                1,
                Integer.MAX_VALUE,
                OptionalInt.of(30)
        );

        DifficultyStats updated = stats.withLoss();

        assertThat(updated.losses())
                .isEqualTo(Integer.MAX_VALUE);

        assertThat(updated.wins()).isEqualTo(1);
        assertThat(updated.bestTimeSeconds())
                .isEqualTo(OptionalInt.of(30));
    }

    @TmsLink("REQ-039")
    @Test
    @DisplayName("AC-2: Should reject best time when wins counter is zero")
    @Story("Statistics validation")
    @Description(
            "Verifies that the constructor rejects statistics "
                    + "containing a best completion time when "
                    + "there are no recorded wins."
    )
    void constructorRejectsBestTimeWithoutWins() {

        assertThatThrownBy(() ->
                new DifficultyStats(
                        0,
                        5,
                        OptionalInt.of(30)
                ))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

