package smoke;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.Scene;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import support.RealAppTestBase;
import ui.UiIds;

import static org.assertj.core.api.Assertions.assertThat;

/** Smoke tests for the Minesweeper application startup.
 *
 * <p>Starts the real application (real controller, real statistics
 * repository on a temporary file) and verifies that the main window is
 * shown with the main menu.</p>
 */
@Epic("Game")
@Feature("Smoke Testing")
@Severity(SeverityLevel.BLOCKER)
@Tag("Smoke")
class ApplicationStartupSmokeTest extends RealAppTestBase {

    @Test
    @Story("Application startup")
    @DisplayName("Should launch application successfully")
    @Description("Verifies that the real application starts and "
            + "displays its primary window.")
    void shouldLaunchApplicationSuccessfully() {

        assertThat(stage.isShowing()).isTrue();
    }

    @Test
    @Story("Application startup")
    @DisplayName("Should show the main menu on startup")
    @Description("Verifies that the primary scene contains the main menu "
            + "with the play and statistics buttons.")
    void shouldShowMainMenuOnStartup() {

        Scene scene = stage.getScene();

        assertThat(scene).isNotNull();
        assertThat(scene.getRoot()).isNotNull();
        assertThat(isPresent(UiIds.PLAY_BUTTON)).isTrue();
        assertThat(isPresent(UiIds.STATISTICS_BUTTON)).isTrue();
    }

    @Test
    @Story("Application startup")
    @DisplayName("Should display application with correct configuration")
    @Description("Verifies the window title, size and resizing "
            + "configuration.")
    void shouldDisplayApplicationWithCorrectConfiguration() {

        assertThat(stage.getTitle()).isEqualTo("Minesweeper");
        assertThat(stage.isResizable()).isFalse();

        assertThat(stage.getWidth()).isEqualTo(420);
        assertThat(stage.getHeight()).isEqualTo(850);
    }
}
