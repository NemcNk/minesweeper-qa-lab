package app;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import javafx.application.Application;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import ui.MinesweeperApp;

import static org.mockito.Mockito.mockStatic;

/** Integration tests for the {@link Main} class.
 *
 * <p>Verifies application startup and delegation
 * to the JavaFX application entry point.*/
@Epic("Game")
@Feature("Application")
@Severity(SeverityLevel.BLOCKER)
@Tag("Integration")
class MainTest {

    /** Verifies that the JavaFX application is launched
     * with the correct application class and command-line arguments.
     */
    @Test
    @Story("Application startup")
    @DisplayName("Should launch the JavaFX application")
    @Description(
            "Verifies that the Main entry point delegates application startup "
                    + "to JavaFX using MinesweeperApp.class and passes "
                    + "the original command-line arguments."
    )
    void shouldLaunchJavaFxApplication() {
        String[] args = {};

        // Mock the static methods of the JavaFX Application class.
        try (MockedStatic<Application> applicationMock =
                     mockStatic(Application.class)) {

            // Execute the application entry point.
            Main.main(args);

            // Verify that the application is launched with the expected arguments.
            applicationMock.verify(() ->
                    Application.launch(MinesweeperApp.class, args)
            );
        }
    }
}

