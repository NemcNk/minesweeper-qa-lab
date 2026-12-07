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
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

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

    private MineIconAnimation animation;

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
    @DisplayName("Should ignore explosion while another is running")
    @Story("Explosion animation")
    @Description(
            "Verifies that a second explosion request is ignored "
                    + "while the first explosion animation is running "
                    + "and its callback is executed only once."
    )
    void ignoresExplosionWhileBusy() {

        AtomicInteger callbackCount = new AtomicInteger();

        interact(() -> {
            animation.explodeThen(callbackCount::incrementAndGet);
            animation.explodeThen(callbackCount::incrementAndGet);
        });

        pauseTest(1800);

        org.testfx.util.WaitForAsyncUtils.waitForFxEvents();

        assertThat(callbackCount.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should execute callback after explosion")
    @Story("Explosion callback")
    @Description(
            "Verifies that the supplied callback is executed "
                    + "after the explosion animation finishes."
    )
    void executesCallbackAfterExplosion() {

        AtomicInteger callbackCount = new AtomicInteger();

        interact(() ->
                animation.explodeThen(callbackCount::incrementAndGet)
        );

        pauseTest(1800);

        org.testfx.util.WaitForAsyncUtils.waitForFxEvents();

        assertThat(callbackCount.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should complete explosion without callback")
    @Story("Explosion callback")
    @Description(
            "Verifies that the explosion animation finishes "
                    + "successfully and resets its busy state "
                    + "when the supplied callback is null."
    )
    void completesExplosionWithoutCallback() throws Exception {

        java.lang.reflect.Field busyField =
                MineIconAnimation.class.getDeclaredField("busy");

        busyField.setAccessible(true);

        interact(() -> animation.explodeThen(null));

        pauseTest(1800);

        org.testfx.util.WaitForAsyncUtils.waitForFxEvents();

        assertThat(busyField.getBoolean(animation))
                .isFalse();
    }

    private void pauseTest(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
