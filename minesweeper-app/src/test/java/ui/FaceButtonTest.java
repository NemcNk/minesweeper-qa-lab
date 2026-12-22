package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.event.Event;
import javafx.scene.Cursor;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for {@link FaceButton}.
 *
 * <p>Verifies initial appearance, facial expressions,
 * restart interaction and mouse press and release behavior.
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.NORMAL)
@Tag("UI")
class FaceButtonTest extends ApplicationTest {

    /** Represents the face button under test. */
    private FaceButton faceButton;

    /** Tracks the number of restart action invocations. */
    private AtomicInteger restartCount;

    /** Initializes the JavaFX stage and creates the button. */
    @Override
    public void start(javafx.stage.Stage stage) {

        restartCount = new AtomicInteger();

        faceButton = new FaceButton(restartCount::incrementAndGet);

        stage.setScene(
                new javafx.scene.Scene(
                        new javafx.scene.layout.StackPane(faceButton)
                )
        );

        stage.show();
    }


    @TmsLink("REQ-038")
    @Test
    @DisplayName("Should initialize with playing expression")
    @Story("Button initialization")
    @Description(
            "Verifies that the button has the expected dimensions, "
                    + "hand cursor and initial playing expression."
    )
    void initializesPlayingFace() {

        interact(() -> {

            assertThat(faceButton.getWidth())
                    .isEqualTo(42);

            assertThat(faceButton.getHeight())
                    .isEqualTo(42);

            assertThat(faceButton.getCursor())
                    .isEqualTo(Cursor.HAND);

            assertThat(snapshot())
                    .isNotNull();
        });
    }


    @TmsLink("REQ-038")
    @Test
    @DisplayName("Should render lost expression")
    @Story("Game result presentation")
    @Description(
            "Verifies that changing the face to LOST "
                    + "updates the rendered facial expression."
    )
    void rendersLostFace() {

        interact(() -> {

            WritableImage playing = snapshot();

            faceButton.setFace(FaceButton.Face.LOST);

            WritableImage lost = snapshot();

            assertThat(hasDifferentPixels(playing, lost))
                    .isTrue();
        });
    }

    @TmsLink("REQ-038")
    @Test
    @DisplayName("Should render won expression")
    @Story("Game result presentation")
    @Description(
            "Verifies that changing the face to WON "
                    + "updates the rendered facial expression."
    )
    void rendersWonFace() {

        interact(() -> {

            WritableImage playing = snapshot();

            faceButton.setFace(FaceButton.Face.WON);

            WritableImage won = snapshot();

            assertThat(hasDifferentPixels(playing, won))
                    .isTrue();
        });
    }

    @TmsLink("REQ-038")
    @Test
    @DisplayName("Should render different final expressions")
    @Story("Game result presentation")
    @Description(
            "Verifies that winning and losing states "
                    + "produce different visual representations."
    )
    void rendersDifferentFinalExpressions() {

        interact(() -> {

            faceButton.setFace(FaceButton.Face.WON);
            WritableImage won = snapshot();

            faceButton.setFace(FaceButton.Face.LOST);
            WritableImage lost = snapshot();

            assertThat(hasDifferentPixels(won, lost))
                    .isTrue();
        });
    }

    @Test
    @DisplayName("Should preserve appearance when setting same face")
    @Story("Game result presentation")
    @Description(
            "Verifies that assigning the currently active facial "
                    + "expression does not change the rendered content."
    )
    void preservesAppearanceForSameFace() {

        interact(() -> {

            faceButton.setFace(FaceButton.Face.PLAYING);

            WritableImage original = snapshot();

            faceButton.setFace(FaceButton.Face.PLAYING);

            WritableImage repeated = snapshot();

            assertThat(hasDifferentPixels(original, repeated))
                    .isFalse();
        });
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("Should invoke restart action on primary click")
    @Story("Restart interaction")
    @Description(
            "Verifies that clicking the button with the primary "
                    + "mouse button invokes the supplied restart action."
    )
    void invokesRestartActionOnPrimaryClick() {

        interact(() ->
                Event.fireEvent(
                        faceButton,
                        mouseEvent(MouseEvent.MOUSE_CLICKED, MouseButton.PRIMARY)
                )
        );

        assertThat(restartCount.get())
                .isEqualTo(1);
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("AC-5: Should ignore secondary mouse click")
    @Story("Restart interaction")
    @Description(
            "Verifies that clicking the button with a secondary "
                    + "mouse button does not invoke the restart action."
    )
    void ignoresSecondaryClick() {

        interact(() ->
                Event.fireEvent(
                        faceButton,
                        mouseEvent(MouseEvent.MOUSE_CLICKED, MouseButton.SECONDARY)
                )
        );

        assertThat(restartCount.get())
                .isZero();
    }

    @Test
    @DisplayName("Should press button on primary mouse press")
    @Story("Button interaction")
    @Description(
            "Verifies that a primary mouse press scales "
                    + "the button down to indicate interaction."
    )
    void scalesDownOnPrimaryPress() {

        interact(() ->
                Event.fireEvent(
                        faceButton,
                        mouseEvent(MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY)
                )
        );

        assertThat(faceButton.getScaleX())
                .isEqualTo(0.92);

        assertThat(faceButton.getScaleY())
                .isEqualTo(0.92);
    }

    @Test
    @DisplayName("Should restore button scale on primary mouse release")
    @Story("Button interaction")
    @Description(
            "Verifies that releasing the primary mouse button "
                    + "restores the original button scale."
    )
    void restoresScaleOnPrimaryRelease() {

        interact(() -> {

            Event.fireEvent(
                    faceButton,
                    mouseEvent(MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY)
            );

            Event.fireEvent(
                    faceButton,
                    mouseEvent(MouseEvent.MOUSE_RELEASED, MouseButton.PRIMARY)
            );
        });

        assertThat(faceButton.getScaleX())
                .isEqualTo(1);

        assertThat(faceButton.getScaleY())
                .isEqualTo(1);
    }

    @Test
    @DisplayName("Should ignore secondary mouse press")
    @Story("Button interaction")
    @Description(
            "Verifies that pressing the secondary mouse button "
                    + "does not change the button scale."
    )
    void ignoresSecondaryPress() {

        interact(() ->
                Event.fireEvent(
                        faceButton,
                        mouseEvent(MouseEvent.MOUSE_PRESSED, MouseButton.SECONDARY)
                )
        );

        assertThat(faceButton.getScaleX())
                .isEqualTo(1);

        assertThat(faceButton.getScaleY())
                .isEqualTo(1);
    }

    @Test
    @DisplayName("Should ignore secondary mouse release")
    @Story("Button interaction")
    @Description(
            "Verifies that releasing the secondary mouse button "
                    + "does not change the button scale."
    )
    void ignoresSecondaryRelease() {

        interact(() -> {

            Event.fireEvent(
                    faceButton,
                    mouseEvent(MouseEvent.MOUSE_PRESSED, MouseButton.PRIMARY)
            );

            Event.fireEvent(
                    faceButton,
                    mouseEvent(MouseEvent.MOUSE_RELEASED, MouseButton.SECONDARY)
            );
        });

        assertThat(faceButton.getScaleX())
                .isEqualTo(0.92);

        assertThat(faceButton.getScaleY())
                .isEqualTo(0.92);
    }

    @TmsLink("REQ-005")
    @Test
    @DisplayName("Should allow repeated restart clicks")
    @Story("Restart interaction")
    @Description(
            "Verifies that every primary mouse click independently "
                    + "invokes the restart action."
    )
    void allowsRepeatedRestartClicks() {

        interact(() -> {

            Event.fireEvent(
                    faceButton,
                    mouseEvent(MouseEvent.MOUSE_CLICKED, MouseButton.PRIMARY)
            );

            Event.fireEvent(
                    faceButton,
                    mouseEvent(MouseEvent.MOUSE_CLICKED, MouseButton.PRIMARY)
            );
        });

        assertThat(restartCount.get())
                .isEqualTo(2);
    }

    /** Creates a mouse event for the specified event type and button.
     *
     * @param eventType the mouse event type
     * @param button the mouse button
     * @return the constructed mouse event
     */
    private MouseEvent mouseEvent(
            javafx.event.EventType<MouseEvent> eventType,
            MouseButton button
    ) {

        return new MouseEvent(
                eventType,
                10, 10,
                10, 10,
                button,
                1,
                false, false, false, false,
                true, false, false,
                false, false, false,
                null
        );
    }

    /** Captures the current button appearance.
     *
     * @return the rendered image
     */
    private WritableImage snapshot() {

        return faceButton.snapshot(
                null,
                new WritableImage(42, 42)
        );
    }

    /** Determines whether two images contain different pixels.
     *
     * @param first the first image
     * @param second the second image
     * @return true when at least one pixel differs
     */
    private boolean hasDifferentPixels(
            WritableImage first,
            WritableImage second
    ) {

        for (int x = 0; x < first.getWidth(); x++) {
            for (int y = 0; y < first.getHeight(); y++) {

                if (!first.getPixelReader()
                        .getColor(x, y)
                        .equals(second.getPixelReader().getColor(x, y))) {
                    return true;
                }
            }
        }

        return false;
    }
}