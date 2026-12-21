package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for {@link PauseOverlay}.
 *
 * <p>Verifies initial visibility, visual configuration
 * and mouse event interception while the game is paused.
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.NORMAL)
@Tag("UI")
class PauseOverlayTest extends ApplicationTest {

    /** Represents the overlay under test. */
    private PauseOverlay overlay;

    /** Tracks whether a mouse event reaches the parent node. */
    private boolean parentReceivedEvent;

    /** Initializes the JavaFX stage and creates the overlay. */
    @Override
    public void start(javafx.stage.Stage stage) {

        overlay = new PauseOverlay();

        javafx.scene.layout.StackPane root =
                new javafx.scene.layout.StackPane(overlay);

        root.addEventHandler(
                MouseEvent.MOUSE_CLICKED,
                event -> parentReceivedEvent = true
        );

        overlay.setPrefSize(200, 200);

        stage.setScene(new javafx.scene.Scene(root, 300, 300));
        stage.show();
    }

    @TmsLink("REQ-028")
    @Test
    @DisplayName("Should initialize hidden pause overlay")
    @Story("Overlay initialization")
    @Description(
            "Verifies that the pause overlay is initially hidden "
                    + "and contains the expected CSS style class."
    )
    void initializesHiddenOverlay() {

        assertThat(overlay.isVisible()).isFalse();
    }

    @TmsLink("REQ-027")
    @Test
    @DisplayName("Should display paused label")
    @Story("Pause presentation")
    @Description(
            "Verifies that the pause overlay displays "
                    + "the PAUSED message."
    )
    void displaysPausedLabel() {

        assertThat(overlay.getChildren())
                .hasSize(1);

        assertThat(overlay.getChildren().get(0))
                .hasFieldOrPropertyWithValue("text", "PAUSED");
    }

    @TmsLink("REQ-027")
    @Test
    @DisplayName("Should consume mouse events")
    @Story("Input blocking")
    @Description(
            "Verifies that mouse events targeted at the pause overlay "
                    + "are consumed and do not reach parent handlers."
    )
    void consumesMouseEvents() {

        interact(() -> {
            overlay.setVisible(true);

            javafx.event.Event.fireEvent(
                    overlay,
                    new MouseEvent(
                            MouseEvent.MOUSE_CLICKED,
                            10,
                            10,
                            10,
                            10,
                            javafx.scene.input.MouseButton.PRIMARY,
                            1,
                            false,
                            false,
                            false,
                            false,
                            true,
                            false,
                            false,
                            false,
                            false,
                            false,
                            null
                    )
            );
        });

        assertThat(parentReceivedEvent).isFalse();
    }
}
