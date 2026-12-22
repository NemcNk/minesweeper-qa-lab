package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.testfx.framework.junit5.ApplicationTest;
import stats.JsonStatsRepository;

import java.awt.*;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.*;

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

    /**
     * Restores the application configuration after each test
     * by removing the custom statistics file path system property.
     */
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

    @TmsLink("REQ-057")
    @Test
    @DisplayName("AC-1: Should disable window resizing")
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


    @Test
    @DisplayName("Should resolve configured statistics file path")
    @Story("Statistics configuration")
    @Description(
            "Verifies that the configured statistics file path "
                    + "is correctly converted into a Path."
    )
    void resolvesConfiguredStatisticsFilePath() {

        String configuredPath = "target/test-statistics.json";

        System.setProperty(
                "minesweeper.stats.path",
                configuredPath
        );

        assertThat(application.resolveStatsPath())
                .isEqualTo(Path.of(configuredPath));
    }

    @Test
    @DisplayName("Should use default statistics file path")
    @Story("Statistics configuration")
    @Description(
            "Verifies that the default statistics file path is used "
                    + "when the system property is missing."
    )
    void usesDefaultStatisticsFilePath() {

        System.clearProperty("minesweeper.stats.path");

        assertThat(application.resolveStatsPath())
                .isEqualTo(JsonStatsRepository.defaultFile());
    }

    @Test
    @DisplayName("Should use default path when configured path is blank")
    @Story("Statistics configuration")
    @Description(
            "Verifies that the default statistics file path is used "
                    + "when the configured system property is blank."
    )
    void usesDefaultPathWhenConfiguredPathIsBlank() {

        System.setProperty("minesweeper.stats.path", "   ");

        assertThat(application.resolveStatsPath())
                .isEqualTo(JsonStatsRepository.defaultFile());
    }


    @Test
    @DisplayName("Should handle Dock icon configuration exception")
    @Story("Application initialization")
    @Description(
            "Verifies that an exception during Dock icon configuration "
                    + "is handled without interrupting application execution."
    )
    void handlesDockIconConfigurationException() {

        try (MockedStatic<Taskbar> taskbarMock =
                     mockStatic(Taskbar.class)) {

            taskbarMock.when(Taskbar::isTaskbarSupported)
                    .thenThrow(new RuntimeException("Test exception"));

            assertThatCode(() -> application.setDockIcon())
                    .doesNotThrowAnyException();
        }
    }


    @Test
    @DisplayName("Should skip Dock icon when Taskbar is unsupported")
    @Story("Application initialization")
    @Description(
            "Verifies that Dock icon configuration is skipped "
                    + "when Taskbar is not supported."
    )
    void skipsDockIconWhenTaskbarIsUnsupported() {

        try (MockedStatic<Taskbar> taskbarMock =
                     mockStatic(Taskbar.class)) {

            taskbarMock.when(Taskbar::isTaskbarSupported)
                    .thenReturn(false);

            assertThatCode(() -> application.setDockIcon())
                    .doesNotThrowAnyException();

            taskbarMock.verify(Taskbar::isTaskbarSupported);
            taskbarMock.verifyNoMoreInteractions();
        }
    }


    @Test
    @DisplayName("Should skip Dock icon when icon feature is unsupported")
    @Story("Application initialization")
    @Description(
            "Verifies that Dock icon configuration is skipped "
                    + "when the ICON_IMAGE feature is unsupported."
    )
    void skipsDockIconWhenIconFeatureIsUnsupported() {

        Taskbar taskbar = mock(Taskbar.class);

        try (MockedStatic<Taskbar> taskbarMock =
                     mockStatic(Taskbar.class)) {

            taskbarMock.when(Taskbar::isTaskbarSupported)
                    .thenReturn(true);

            taskbarMock.when(Taskbar::getTaskbar)
                    .thenReturn(taskbar);

            when(taskbar.isSupported(Taskbar.Feature.ICON_IMAGE))
                    .thenReturn(false);

            assertThatCode(() -> application.setDockIcon())
                    .doesNotThrowAnyException();

            verify(taskbar).isSupported(Taskbar.Feature.ICON_IMAGE);
            verifyNoMoreInteractions(taskbar);
        }
    }
}
