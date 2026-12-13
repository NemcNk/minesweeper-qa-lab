package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;
import org.testfx.util.WaitForAsyncUtils;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** UI tests for {@link MineIconAnimation}.
 *
 * <p>Verifies initialization, explosion animation,
 * callback execution and prevention of concurrent explosions.
 */
@Epic("Game")
@Feature("Bomb Icon Animation")
@Severity(SeverityLevel.MINOR)
@Tag("UI")
class MineIconAnimationTest extends ApplicationTest {

    /** Maximum time allowed for asynchronous animation operations. */
    private static final int TIMEOUT_SECONDS = 5;

    /** How long a "nothing else must happen" check observes the icon. */
    private static final int OBSERVATION_MS = 500;

    /** Represents the mine icon animation component under test. */
    private MineIconAnimation animation;

    /** Initializes the mine icon animation with its image
     * and displays it in the primary application stage.
     */
    @Override
    public void start(Stage stage) {

        Image image = new Image(
                getClass().getResourceAsStream(
                        "/images/iconModern.png"
                )
        );

        animation = new MineIconAnimation(image, false);

        stage.setScene(new Scene(animation));
        stage.show();
    }
    @Test
    @DisplayName("Should execute callback after explosion")
    @Story("Explosion callback")
    @Description("Verifies that the callback runs exactly once when the explosion finishes.")
    void executesCallbackAfterExplosion() throws Exception {
        AtomicInteger callbackCount = new AtomicInteger();

        interact(() -> animation.explodeThen(callbackCount::incrementAndGet));

        waitForCount(callbackCount, 1);
    }

    @Test
    @DisplayName("Should ignore explosion while another is running")
    @Story("Explosion animation")
    @Description("Verifies that a second explosion requested while one is running is ignored.")
    void ignoresExplosionWhileBusy() throws Exception {
        AtomicInteger callbackCount = new AtomicInteger();

        interact(() -> {
            animation.explodeThen(callbackCount::incrementAndGet);
            animation.explodeThen(callbackCount::incrementAndGet);
        });

        waitForCount(callbackCount, 1);
        assertThatThrownBy(() -> WaitForAsyncUtils.waitFor(
                OBSERVATION_MS, TimeUnit.MILLISECONDS,
                () -> callbackCount.get() > 1
        )).isInstanceOf(TimeoutException.class);
    }

    @Test
    @DisplayName("Should allow another explosion after a callback-less one finished")
    @Story("Explosion callback")
    @Description("Verifies that an explosion without callback finishes and releases the icon for the next one.")
    void allowsNewExplosionAfterExplosionWithoutCallback() throws Exception {
        AtomicInteger callbackCount = new AtomicInteger();
        interact(() -> animation.explodeThen(null));

        // New requests are ignored while the first explosion is running,
        // so keep asking until the icon accepts one.
        WaitForAsyncUtils.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS, () -> {
            if (callbackCount.get() == 0) {
                interact(() -> animation.explodeThen(callbackCount::incrementAndGet));
            }
            return callbackCount.get() == 1;
        });
    }

    /** Waits until the specified counter reaches the expected value.
     *
     * @param counter the counter tracking callback executions
     * @param expected the expected counter value
     * @throws TimeoutException if the counter does not reach
     *                          the expected value within the configured timeout
     */
    private static void waitForCount(AtomicInteger counter, int expected)
            throws TimeoutException {
        WaitForAsyncUtils.waitFor(
                TIMEOUT_SECONDS, TimeUnit.SECONDS,
                () -> counter.get() == expected
        );
    }
}
