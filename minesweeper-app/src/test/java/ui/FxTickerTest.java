package ui;

import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import java.util.concurrent.TimeoutException;
import org.testfx.util.WaitForAsyncUtils;
import javafx.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** UI tests for the FxTicker component.
 *
 * <p>Verifies timer execution, lifecycle management,
 * pause and resume functionality, and correct handling
 * of timer state transitions.</p>
 */
@Epic("Game")
@Feature("Game Timer")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class FxTickerTest extends ApplicationTest {

    /** Short tick period (test seam) so the tests never wait for real seconds. */
    private static final int PERIOD_MS = 50;

    /** Maximum time allowed for asynchronous timer operations. */
    private static final int TIMEOUT_SECONDS = 5;

    /** How long a "nothing must happen" check observes the ticker. */
    private static final int QUIET_WINDOW_MS = 300;

    /** Represents the timer component under test. */
    private FxTicker ticker;

    /** Initializes the ticker with a short interval for testing. */
    @Override
    public void start(javafx.stage.Stage stage) {
        ticker = new FxTicker(Duration.millis(PERIOD_MS));
    }

    /** Stops the ticker after each test to prevent background execution. */
    @AfterEach
    void stopTicker() {
        interact(() -> ticker.stop());
    }

    @TmsLink("REQ-024")
    @Test
    @DisplayName("Should execute tick action after starting")
    @Story("Timer execution")
    @Description("Verifies that the tick action is executed after the ticker is started.")
    void executesTickAfterStarting() throws Exception {
        AtomicInteger ticks = new AtomicInteger();

        interact(() -> ticker.start(ticks::incrementAndGet));

        waitForTicksAbove(ticks, 0);
    }

    @TmsLink("REQ-025")
    @Test
    @DisplayName("Should stop timer")
    @Story("Timer lifecycle")
    @Description("Verifies that no more ticks are produced after the ticker is stopped.")
    void stopsTimer() throws Exception {
        AtomicInteger ticks = new AtomicInteger();
        interact(() -> ticker.start(ticks::incrementAndGet));
        waitForTicksAbove(ticks, 0);

        interact(() -> ticker.stop());

        assertNoNewTicks(ticks);
    }

    @TmsLink("REQ-027")
    @Test
    @DisplayName("Should pause timer")
    @Story("Timer lifecycle")
    @Description("Verifies that no ticks are produced while the ticker is paused.")
    void pausesTimer() throws Exception {
        AtomicInteger ticks = new AtomicInteger();
        interact(() -> ticker.start(ticks::incrementAndGet));
        waitForTicksAbove(ticks, 0);

        interact(() -> ticker.pause());

        assertNoNewTicks(ticks);
    }

    @TmsLink("REQ-028")
    @Test
    @DisplayName("Should resume paused timer")
    @Story("Timer lifecycle")
    @Description("Verifies that a paused ticker produces ticks again after resume.")
    void resumesPausedTimer() throws Exception {
        AtomicInteger ticks = new AtomicInteger();
        interact(() -> {
            ticker.start(ticks::incrementAndGet);
            ticker.pause();
        });
        assertNoNewTicks(ticks);
        int ticksWhilePaused = ticks.get();

        interact(() -> ticker.resume());

        waitForTicksAbove(ticks, ticksWhilePaused);
    }

    @Test
    @DisplayName("Should ignore pause, resume and stop before start")
    @Story("Timer initialization")
    @Description("Verifies that controlling a ticker that was never started does not fail.")
    void ignoresControlCallsBeforeStart() {
        interact(() ->
                assertThatCode(() -> {
                    ticker.pause();
                    ticker.resume();
                    ticker.stop();
                }).doesNotThrowAnyException()
        );
    }

    @Test
    @DisplayName("Should replace previously running timer")
    @Story("Timer lifecycle")
    @Description("Verifies that starting a ticker again cancels the previous tick action.")
    void replacesPreviouslyRunningTimer() throws Exception {
        AtomicInteger firstTicks = new AtomicInteger();
        AtomicInteger secondTicks = new AtomicInteger();
        interact(() -> ticker.start(firstTicks::incrementAndGet));
        waitForTicksAbove(firstTicks, 0);

        interact(() -> ticker.start(secondTicks::incrementAndGet));

        waitForTicksAbove(secondTicks, 0);
        assertNoNewTicks(firstTicks);
    }

    /** Waits until the tick counter exceeds the specified value.
     *
     * @param ticks the counter tracking executed timer ticks
     * @param value the value that the counter must exceed
     * @throws TimeoutException if the expected tick is not produced
     *                          within the configured timeout
     */
    private static void waitForTicksAbove(AtomicInteger ticks, int value)
            throws TimeoutException {
        WaitForAsyncUtils.waitFor(
                TIMEOUT_SECONDS, TimeUnit.SECONDS,
                () -> ticks.get() > value
        );
    }

    /** Observes the tick counter for a short period
     * and verifies that no additional ticks are produced.
     *
     * @param ticks the counter tracking executed timer ticks
     */
    private static void assertNoNewTicks(AtomicInteger ticks) {
        int before = ticks.get();
        assertThatThrownBy(() -> WaitForAsyncUtils.waitFor(
                QUIET_WINDOW_MS, TimeUnit.MILLISECONDS,
                () -> ticks.get() != before
        )).isInstanceOf(TimeoutException.class);
    }
}
