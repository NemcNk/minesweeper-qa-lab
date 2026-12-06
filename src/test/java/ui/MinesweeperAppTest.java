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
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for {@link MinesweeperApp}.
 *
 * <p>Verifies application initialization, stage configuration,
 * scene creation, stylesheet loading and application icons.
 */
@Epic("Game")
@Feature("Application")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class MinesweeperAppTest extends ApplicationTest {

    /** Represents the primary application stage. */
    private Stage stage;

    /** Represents the application under test. */
    private MinesweeperApp application;

    /** Initializes the JavaFX application and displays its main window. */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        application = new MinesweeperApp();

        application.start(stage);
    }

    @AfterEach
    @DisplayName("Restore application configuration")
    void restoreConfiguration() {
        System.clearProperty("minesweeper.stats.path");
    }

    @Test
    @DisplayName("Should initialize application window")
    @Story("Application initialization")
    @Description(
            "Verifies that the application initializes its primary "
                    + "window and displays it successfully."
    )
    void initializesApplicationWindow() {

        assertThat(stage.isShowing()).isTrue();
    }

    @Test
    @DisplayName("Should set application title")
    @Story("Application initialization")
    @Description(
            "Verifies that the application window has the expected title."
    )
    void setsApplicationTitle() {

        assertThat(stage.getTitle()).isEqualTo("Minesweeper");
    }

    @Test
    @DisplayName("Should create application scene")
    @Story("Scene initialization")
    @Description(
            "Verifies that the application creates and assigns "
                    + "a non-null JavaFX scene."
    )
    void createsApplicationScene() {

        assertThat(stage.getScene()).isNotNull();
    }

    @Test
    @DisplayName("Should configure application scene")
    @Story("Scene initialization")
    @Description(
            "Verifies that the application scene contains "
                    + "the main application content."
    )
    void configuresApplicationScene() {

        Scene scene = stage.getScene();

        assertThat(scene.getRoot()).isNotNull();
    }

    @Test
    @DisplayName("Should load application stylesheet")
    @Story("Scene initialization")
    @Description(
            "Verifies that the application stylesheet is successfully "
                    + "attached to the main scene."
    )
    void loadsApplicationStylesheet() {

        assertThat(stage.getScene().getStylesheets())
                .hasSize(1)
                .allMatch(stylesheet ->
                        stylesheet.endsWith("/styles/application.css")
                );
    }

    @Test
    @DisplayName("Should disable window resizing")
    @Story("Window configuration")
    @Description(
            "Verifies that the application window cannot be resized."
    )
    void disablesWindowResizing() {

        assertThat(stage.isResizable()).isFalse();
    }

    @Test
    @DisplayName("Should load application icon")
    @Story("Window configuration")
    @Description(
            "Verifies that the application window contains "
                    + "a successfully loaded icon."
    )
    void loadsApplicationIcon() {

        assertThat(stage.getIcons())
                .isNotEmpty()
                .noneMatch(Image::isError);
    }
}
