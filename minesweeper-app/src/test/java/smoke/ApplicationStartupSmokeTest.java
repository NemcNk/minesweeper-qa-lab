package smoke;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import javafx.scene.Scene;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import ui.MinesweeperApp;

import static org.assertj.core.api.Assertions.assertThat;

/** Smoke tests for the Minesweeper application startup.
 *
 * <p>Verifies that the application can be initialized,
 * its main window displayed and the primary scene created.</p>
 */
@Epic("Application")
@Feature("Smoke Testing")
@Severity(SeverityLevel.BLOCKER)
@Tag("Smoke")
class ApplicationStartupSmokeTest extends ApplicationTest {

    /** Represents the primary application stage. */
    private Stage stage;

    /** Initializes and launches the Minesweeper application. */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;

        MinesweeperApp application = new MinesweeperApp();

        application.start(stage);
    }

    @Test
    @Story("Application startup")
    @DisplayName("Should launch application successfully")
    @Description(
            "Verifies that the Minesweeper application starts "
                    + "successfully and displays its primary window."
    )
    void shouldLaunchApplicationSuccessfully() {

        assertThat(stage.isShowing()).isTrue();
    }

    @Test
    @Story("Application startup")
    @DisplayName("Should initialize primary application scene")
    @Description(
            "Verifies that the application creates a scene "
                    + "with a valid root container."
    )
    void shouldInitializePrimaryScene() {

        Scene scene = stage.getScene();

        assertThat(scene).isNotNull();
        assertThat(scene.getRoot()).isNotNull();
    }

    @Test
    @Story("Application startup")
    @DisplayName("Should display application with correct configuration")
    @Description(
            "Verifies that the application window has the expected "
                    + "title, dimensions and resizing configuration."
    )
    void shouldDisplayApplicationWithCorrectConfiguration() {

        assertThat(stage.getTitle()).isEqualTo("Minesweeper");
        assertThat(stage.isResizable()).isFalse();

        assertThat(stage.getWidth()).isEqualTo(420);
        assertThat(stage.getHeight()).isEqualTo(850);
    }
}