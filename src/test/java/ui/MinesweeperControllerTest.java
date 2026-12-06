package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import stats.StatsRepository;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.mockito.Mockito.mock;

/** UI tests for {@link MinesweeperController}.
 *
 * <p>Verifies controller initialization, main menu creation,
 * window configuration and navigation between application screens.
 */
@Epic("Game")
@Feature("Application Controller")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class MinesweeperControllerTest extends ApplicationTest {

    /** Represents the primary application stage. */
    private Stage stage;

    /** Represents the statistics repository. */
    private StatsRepository stats;

    /** Represents the controller under test. */
    private MinesweeperController controller;

    /** Initializes the JavaFX stage and controller. */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        stats = mock(StatsRepository.class);

        controller = new MinesweeperController(stage, stats);

        stage.show();
    }

    @Test
    @DisplayName("Should create controller")
    @Story("Controller initialization")
    @Description(
            "Verifies that the controller is successfully initialized "
                    + "with a stage and statistics repository."
    )
    void createsController() {

        assertThat(controller).isNotNull();
    }

    @Test
    @DisplayName("Should reject null stage")
    @Story("Controller initialization")
    @Description(
            "Verifies that the controller rejects a null application stage."
    )
    void rejectsNullStage() {

        assertThatNullPointerException()
                .isThrownBy(() ->
                        new MinesweeperController(null, stats)
                );
    }

    @Test
    @DisplayName("Should reject null statistics repository")
    @Story("Controller initialization")
    @Description(
            "Verifies that the controller rejects a null statistics repository."
    )
    void rejectsNullStatisticsRepository() {

        assertThatNullPointerException()
                .isThrownBy(() ->
                        new MinesweeperController(stage, null)
                );
    }

    @Test
    @DisplayName("Should create main application content")
    @Story("Main menu")
    @Description(
            "Verifies that createContent returns a non-null root "
                    + "container containing the main menu."
    )
    void createsMainContent() {

        AtomicReference<StackPane> contentReference =
                new AtomicReference<>();

        interact(() ->
                contentReference.set(controller.createContent())
        );

        assertThat(contentReference.get()).isNotNull();
        assertThat(contentReference.get().getChildren())
                .hasSize(1);
    }

    @Test
    @DisplayName("Should display main menu")
    @Story("Main menu")
    @Description(
            "Verifies that the main menu is displayed after "
                    + "creating the application content."
    )
    void displaysMainMenu() {

        AtomicReference<StackPane> contentReference =
                new AtomicReference<>();

        interact(() ->
                contentReference.set(controller.createContent())
        );

        assertThat(contentReference.get().getChildren())
                .hasSize(1);
    }

    @Test
    @DisplayName("Should configure initial window dimensions")
    @Story("Window configuration")
    @Description(
            "Verifies that the initial main menu sets "
                    + "the expected application window dimensions."
    )
    void configuresInitialWindowDimensions() {

        interact(() -> controller.createContent());

        assertThat(stage.getWidth()).isEqualTo(420);
        assertThat(stage.getHeight()).isEqualTo(850);
    }
}
