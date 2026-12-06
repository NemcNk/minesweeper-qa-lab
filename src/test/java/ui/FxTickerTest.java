package ui;

import io.qameta.allure.*;
import javafx.application.Platform;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for FxTicker.
 */
@Epic("Game")
@Feature("Game Timer")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class FxTickerTest extends ApplicationTest {

    private FxTicker ticker;

    @Override
    public void start(javafx.stage.Stage stage) {
        ticker = new FxTicker();
    }

    @Test
    @DisplayName("Should execute tick action after starting")
    @Story("Timer execution")
    void executesTickAfterStarting() throws Exception {

        AtomicInteger ticks = new AtomicInteger();
        CountDownLatch latch = new CountDownLatch(1);

        Platform.runLater(() ->
                ticker.start(() -> {
                    ticks.incrementAndGet();
                    latch.countDown();
                })
        );

        assertThat(latch.await(2, TimeUnit.SECONDS)).isTrue();
        assertThat(ticks.get()).isGreaterThanOrEqualTo(1);

        interact(() -> ticker.stop());
    }

    @Test
    @DisplayName("Should stop timer")
    @Story("Timer lifecycle")
    void stopsTimer() throws Exception {

        AtomicInteger ticks = new AtomicInteger();

        interact(() ->
                ticker.start(ticks::incrementAndGet)
        );

        Thread.sleep(1200);

        interact(() -> ticker.stop());

        int ticksAfterStop = ticks.get();

        Thread.sleep(1200);

        assertThat(ticks.get()).isEqualTo(ticksAfterStop);
    }

    @Test
    @DisplayName("Should pause timer")
    @Story("Timer lifecycle")
    void pausesTimer() throws Exception {

        AtomicInteger ticks = new AtomicInteger();

        interact(() ->
                ticker.start(ticks::incrementAndGet)
        );

        Thread.sleep(1200);

        interact(() -> ticker.pause());

        int ticksAfterPause = ticks.get();

        Thread.sleep(1200);

        assertThat(ticks.get()).isEqualTo(ticksAfterPause);

        interact(() -> ticker.stop());
    }

    @Test
    @DisplayName("Should resume paused timer")
    @Story("Timer lifecycle")
    void resumesPausedTimer() throws Exception {

        AtomicInteger ticks = new AtomicInteger();

        interact(() -> {
            ticker.start(ticks::incrementAndGet);
            ticker.pause();
        });

        interact(() -> ticker.resume());

        Thread.sleep(1500);

        assertThat(ticks.get()).isGreaterThanOrEqualTo(1);

        interact(() -> ticker.stop());
    }

    @Test
    @DisplayName("Should safely pause uninitialized timer")
    @Story("Timer initialization")
    void safelyPausesUninitializedTimer() {

        interact(() -> ticker.pause());

        assertThat(ticker).isNotNull();
    }

    @Test
    @DisplayName("Should safely resume uninitialized timer")
    @Story("Timer initialization")
    void safelyResumesUninitializedTimer() {

        interact(() -> ticker.resume());

        assertThat(ticker).isNotNull();
    }

    @Test
    @DisplayName("Should safely stop uninitialized timer")
    @Story("Timer initialization")
    void safelyStopsUninitializedTimer() {

        interact(() -> ticker.stop());

        assertThat(ticker).isNotNull();
    }

    @Test
    @DisplayName("Should replace previously running timer")
    @Story("Timer lifecycle")
    void replacesPreviouslyRunningTimer() throws Exception {

        AtomicInteger firstTicks = new AtomicInteger();
        AtomicInteger secondTicks = new AtomicInteger();

        interact(() ->
                ticker.start(firstTicks::incrementAndGet)
        );

        Thread.sleep(1200);

        interact(() ->
                ticker.start(secondTicks::incrementAndGet)
        );

        int firstTicksAfterRestart = firstTicks.get();

        Thread.sleep(1200);

        assertThat(firstTicks.get())
                .isEqualTo(firstTicksAfterRestart);

        assertThat(secondTicks.get())
                .isGreaterThanOrEqualTo(1);

        interact(() -> ticker.stop());
    }
}
