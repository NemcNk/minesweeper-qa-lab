package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import javafx.scene.Scene;
import javafx.stage.Stage;

import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for {@link FireworksLayer}.
 *
 * <p>Verifies fireworks initialization, animation lifecycle
 * and rocket launch behavior under different layer dimensions.
 */
@Epic("Game")
@Feature("Fireworks Animation")
@Severity(SeverityLevel.NORMAL)
@Tag("UI")
class FireworksLayerTest extends ApplicationTest {

    /** Represents the fireworks layer under test. */
    private FireworksLayer fireworks;

    /** Initializes the JavaFX stage and creates the fireworks layer. */
    @Override
    public void start(Stage stage) {

        fireworks = new FireworksLayer();

        stage.setScene(new Scene(fireworks, 0, 0));
        stage.show();
    }

    @Test
    @DisplayName("Should initialize fireworks layer")
    @Story("Layer initialization")
    @Description(
            "Verifies that the fireworks layer is successfully "
                    + "initialized with mouse transparency and clipping."
    )
    void initializesFireworksLayer() {

        assertThat(fireworks).isNotNull();
        assertThat(fireworks.isMouseTransparent()).isTrue();
        assertThat(fireworks.getClip()).isNotNull();
        assertThat(fireworks.getChildren()).isEmpty();
    }

    @Test
    @DisplayName("Should start fireworks animation")
    @Story("Animation lifecycle")
    @Description(
            "Verifies that the fireworks animation can be started "
                    + "without throwing an exception."
    )
    void startsFireworksAnimation() {

        interact(fireworks::start);

        assertThat(fireworks).isNotNull();

        interact(fireworks::stop);
    }

    @Test
    @DisplayName("Should stop fireworks animation")
    @Story("Animation lifecycle")
    @Description(
            "Verifies that stopping the fireworks animation "
                    + "removes all active visual effects."
    )
    void stopsFireworksAnimation() {

        interact(() -> {
            fireworks.start();
            fireworks.stop();
        });

        assertThat(fireworks.getChildren()).isEmpty();
    }

    @Test
    @DisplayName("Should not launch fireworks with zero dimensions")
    @Story("Fireworks animation")
    @Description(
            "Verifies that launching fireworks with zero width or height "
                    + "does not create visual effects."
    )
    void doesNotLaunchFireworksWithZeroDimensions() {

        FireworksLayer fireworks = new FireworksLayer();

        interact(() -> {
            fireworks.resize(0, 0);
            fireworks.launchForTesting();
        });

        assertThat(fireworks.getWidth()).isZero();
        assertThat(fireworks.getHeight()).isZero();
        assertThat(fireworks.getChildren()).isEmpty();
    }
}
