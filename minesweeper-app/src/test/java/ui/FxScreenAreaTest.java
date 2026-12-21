package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.geometry.Rectangle2D;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import stats.StatsRepository;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/** UI tests for {@link FxScreenArea}.
 *
 * <p>Verifies that the JavaFX screen source reports a usable area
 * and that the controller uses it by default.
 */
@Epic("Game")
@Feature("Application Controller")
@Severity(SeverityLevel.NORMAL)
@Tag("UI")
class FxScreenAreaTest extends ApplicationTest {

    /** Represents the primary application stage. */
    private Stage stage;

    /** Initializes the JavaFX stage. */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        stage.setScene(new javafx.scene.Scene(new javafx.scene.layout.Pane()));
        stage.show();
    }

    @Test
    @DisplayName("Should report a non-empty primary screen area")
    @Story("Screen area")
    @Description(
            "Verifies that the JavaFX screen source returns "
                    + "an area with positive width and height."
    )
    void reportsNonEmptyScreenArea() {

        Rectangle2D area = new FxScreenArea().visibleBounds();

        assertThat(area.getWidth()).isPositive();
        assertThat(area.getHeight()).isPositive();
    }

    @TmsLink("REQ-057")
    @Test
    @DisplayName("Should fit the window to the real screen by default")
    @Story("Screen area")
    @Description(
            "Verifies that a controller created without an explicit "
                    + "screen source never makes the window larger "
                    + "than the primary screen."
    )
    void defaultControllerFitsPrimaryScreen() {

        AtomicReference<MinesweeperController> reference =
                new AtomicReference<>();

        interact(() -> {
            MinesweeperController controller = new MinesweeperController(
                    stage,
                    mock(StatsRepository.class)
            );
            controller.createContent();
            reference.set(controller);
        });

        Rectangle2D area = new FxScreenArea().visibleBounds();

        assertThat(reference.get()).isNotNull();
        assertThat(stage.getWidth()).isLessThanOrEqualTo(area.getWidth());
        assertThat(stage.getHeight()).isLessThanOrEqualTo(area.getHeight());
    }
}
