package session;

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

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit tests for {@link CountdownTimer}.
 *
 * <p>Verifies countdown initialization, tick notifications,
 * expiration handling, pause and resume behavior,
 * timer reset and stopping.
 */
@Epic("Game")
@Feature("Session Management")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class CountdownTimerTest {

    /** Manual ticker used to control timer progression during tests. */
    private final ManualTicker ticker = new ManualTicker();

    /** Stores the remaining time values received through tick notifications. */
    private final List<Integer> ticks = new ArrayList<>();

    /** Counts the number of times the timer expiration callback is invoked. */
    private int expiredCount;

    /** Creates a countdown timer with the specified time limit.
     *
     * @param limitSeconds initial countdown duration in seconds
     * @return configured countdown timer
     */
    private CountdownTimer timer(int limitSeconds) {
        return new CountdownTimer(
                limitSeconds,
                ticker,
                ticks::add,
                () -> expiredCount++
        );
    }

    /** Verifies that a countdown timer rejects a non-positive
     * time limit.
     */
    @Test
    @Story("Timer initialization")
    @DisplayName("Should reject a non-positive time limit")
    @Description(
            "Verifies that creating a countdown timer with "
                    + "a zero time limit throws IllegalArgumentException."
    )
    void limitMustBePositive() {

        assertThatThrownBy(() -> timer(0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    /** Verifies that the timer reports the remaining time
     * after every tick.
     */
    @TmsLink("REQ-024")
    @Test
    @Story("Countdown execution")
    @DisplayName("Should report the remaining time after every tick")
    @Description(
            "Verifies that each timer tick decreases the remaining "
                    + "time, reports the updated value and correctly "
                    + "tracks elapsed seconds without triggering expiration."
    )
    void reportsRemainingTimeAfterEveryTick() {

        CountdownTimer timer = timer(3);

        timer.start();
        ticker.tick(2);

        assertThat(ticks).containsExactly(2, 1);
        assertThat(timer.getRemainingSeconds()).isEqualTo(1);
        assertThat(timer.getElapsedSeconds()).isEqualTo(2);
        assertThat(expiredCount).isZero();
    }

    /** Verifies that the timer expires exactly once when
     * the remaining time reaches zero and stops the ticker.
     */
    @TmsLink("REQ-024")
    @TmsLink("REQ-032")
    @Test
    @Story("Timer expiration")
    @DisplayName("Should expire exactly once at zero and stop the ticker")
    @Description(
            "Verifies that the timer reports zero seconds, "
                    + "invokes the expiration callback exactly once "
                    + "and stops the ticker after expiration."
    )
    void expiresOnceAtZeroAndStopsTicker() {

        CountdownTimer timer = timer(2);

        timer.start();
        ticker.tick(5);

        assertThat(ticks).containsExactly(1, 0);
        assertThat(expiredCount).isEqualTo(1);
        assertThat(ticker.isRunning()).isFalse();
        assertThat(timer.getRemainingSeconds()).isZero();
    }

    /** Verifies that a paused timer does not count elapsed ticks
     * and resumes counting after being resumed.
     */
    @TmsLink("REQ-027")
    @TmsLink("REQ-028")
    @Test
    @Story("Timer pause and resume")
    @DisplayName("Should pause countdown and resume from the remaining time")
    @Description(
            "Verifies that pausing prevents countdown updates "
                    + "and resuming continues the countdown "
                    + "with the correct remaining time."
    )
    void pausedTimerDoesNotCount() {

        CountdownTimer timer = timer(10);

        timer.start();
        timer.pause();
        ticker.tick(3);

        assertThat(ticks).isEmpty();

        timer.resume();
        ticker.tick();

        assertThat(ticks).containsExactly(9);
    }

    /** Verifies that resetting restores the initial time,
     * notifies the listener and stops the ticker.
     */
    @TmsLink("REQ-005")
    @TmsLink("REQ-022")
    @Test
    @Story("Timer reset")
    @DisplayName("Should restore the initial time and notify the listener on reset")
    @Description(
            "Verifies that resetting the timer restores its "
                    + "initial duration, reports the restored time "
                    + "and stops the ticker."
    )
    void resetRestoresInitialTimeAndNotifies() {

        CountdownTimer timer = timer(10);

        timer.start();
        ticker.tick(4);
        timer.reset();

        assertThat(timer.getRemainingSeconds()).isEqualTo(10);
        assertThat(ticks).last().isEqualTo(10);
        assertThat(ticker.isRunning()).isFalse();
    }

    /** Verifies that stopping the timer prevents further
     * countdown notifications.
     */
    @TmsLink("REQ-025")
    @Test
    @Story("Timer stopping")
    @DisplayName("Should prevent further countdown notifications after stopping")
    @Description(
            "Verifies that stopping the countdown timer "
                    + "prevents subsequent ticks from generating "
                    + "time notifications."
    )
    void stopPreventsFurtherTicks() {

        CountdownTimer timer = timer(10);

        timer.start();
        timer.stop();
        ticker.tick(3);

        assertThat(ticks).isEmpty();
    }
}


