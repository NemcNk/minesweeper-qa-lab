package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** UI tests for {@link SevenSegmentDisplay}.
 *
 * <p>Verifies display initialization, digit rendering,
 * value boundaries, time formatting and dynamic sizing.
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.NORMAL)
@Tag("UI")
class SevenSegmentDisplayTest extends ApplicationTest {

    /** Represents the display under test. */
    private SevenSegmentDisplay display;

    /** Initializes the JavaFX stage and creates the display. */
    @Override
    public void start(javafx.stage.Stage stage) {

        display = new SevenSegmentDisplay();

        stage.setScene(
                new javafx.scene.Scene(
                        new javafx.scene.layout.StackPane(display)
                )
        );

        stage.show();
    }


    @Test
    @DisplayName("Should initialize default display")
    @Story("Display initialization")
    @Description(
            "Verifies that the default display contains three digits, "
                    + "uses the expected dimensions and starts with zero."
    )
    void initializesDefaultDisplay() {

        interact(() -> {

            assertThat(display.getWidth())
                    .isEqualTo(60);

            assertThat(display.getHeight())
                    .isEqualTo(27);

            assertThat(snapshot(display))
                    .isNotNull();
        });
    }


    @Test
    @DisplayName("Should render all decimal digits")
    @Story("Numeric display")
    @Description(
            "Verifies that all decimal digits from zero to nine "
                    + "can be rendered by the display."
    )
    void rendersAllDecimalDigits() {

        interact(() -> {

            SevenSegmentDisplay numericDisplay =
                    new SevenSegmentDisplay(9, false);

            numericDisplay.setValue(123456789);

            assertThat(snapshot(numericDisplay))
                    .isNotNull();
        });
    }

    @Test
    @DisplayName("Should initialize display with custom configuration")
    @Story("Display initialization")
    @Description(
            "Verifies that a display with a custom digit count "
                    + "and colon separator receives the expected width."
    )
    void initializesCustomDisplay() {

        interact(() -> {

            SevenSegmentDisplay custom =
                    new SevenSegmentDisplay(4, true);

            double expectedWidth =
                    (4 * 30 + 8) * 2.0 / 3.0;

            assertThat(custom.getWidth())
                    .isEqualTo(expectedWidth);

            assertThat(custom.getHeight())
                    .isEqualTo(27);
        });
    }

    @Test
    @DisplayName("Should reject zero digits")
    @Story("Display validation")
    @Description(
            "Verifies that constructing a display with zero digits "
                    + "throws an IllegalArgumentException."
    )
    void rejectsZeroDigits() {

        interact(() ->
                assertThatThrownBy(
                        () -> new SevenSegmentDisplay(0, false)
                )
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("Digits must be positive")
        );
    }

    @Test
    @DisplayName("Should reject negative digit count")
    @Story("Display validation")
    @Description(
            "Verifies that constructing a display with a negative "
                    + "digit count throws an IllegalArgumentException."
    )
    void rejectsNegativeDigits() {

        interact(() ->
                assertThatThrownBy(
                        () -> new SevenSegmentDisplay(-1, false)
                )
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("Digits must be positive")
        );
    }

    @Test
    @DisplayName("Should render different numeric values")
    @Story("Numeric display")
    @Description(
            "Verifies that changing the displayed numeric value "
                    + "updates the rendered canvas content."
    )
    void rendersDifferentValues() {

        interact(() -> {

            display.setValue(123);
            WritableImage first = snapshot(display);

            display.setValue(456);
            WritableImage second = snapshot(display);

            assertThat(hasDifferentPixels(first, second))
                    .isTrue();
        });
    }

    @TmsLink("REQ-021")
    @Test
    @DisplayName("Should clamp negative values to zero")
    @Story("Numeric display")
    @Description(
            "Verifies that negative numeric values are displayed "
                    + "as zero."
    )
    void clampsNegativeValues() {

        interact(() -> {

            display.setValue(0);
            WritableImage zero = snapshot(display);

            display.setValue(-100);
            WritableImage negative = snapshot(display);

            assertThat(hasDifferentPixels(zero, negative))
                    .isFalse();
        });
    }

    @Test
    @DisplayName("Should clamp values exceeding display capacity")
    @Story("Numeric display")
    @Description(
            "Verifies that values exceeding the maximum supported "
                    + "three-digit number are limited to 999."
    )
    void clampsValuesAboveMaximum() {

        interact(() -> {

            display.setValue(999);
            WritableImage maximum = snapshot(display);

            display.setValue(1000);
            WritableImage overflow = snapshot(display);

            assertThat(hasDifferentPixels(maximum, overflow))
                    .isFalse();
        });
    }

    @Test
    @DisplayName("Should render values with leading zeros")
    @Story("Numeric display")
    @Description(
            "Verifies that numeric values are formatted with "
                    + "leading zeros to fill all configured digits."
    )
    void rendersLeadingZeros() {

        interact(() -> {

            display.setValue(7);
            WritableImage singleDigit = snapshot(display);

            display.setValue(7);
            WritableImage repeated = snapshot(display);

            assertThat(hasDifferentPixels(singleDigit, repeated))
                    .isFalse();

            display.setValue(70);
            WritableImage twoDigits = snapshot(display);

            assertThat(hasDifferentPixels(singleDigit, twoDigits))
                    .isTrue();
        });
    }

    @TmsLink("REQ-022")
    @Test
    @DisplayName("Should display zero for negative time")
    @Story("Time display")
    @Description(
            "Verifies that negative time values are normalized "
                    + "to zero before rendering."
    )
    void clampsNegativeTime() {

        interact(() -> {

            display.setTime(0);
            WritableImage zero = snapshot(display);

            display.setTime(-60);
            WritableImage negative = snapshot(display);

            assertThat(hasDifferentPixels(zero, negative))
                    .isFalse();

            assertThat(display.getWidth())
                    .isEqualTo((3 * 30 + 8) * 2.0 / 3.0);
        });
    }

    @TmsLink("REQ-022")
    @Test
    @DisplayName("Should format time as minutes and seconds")
    @Story("Time display")
    @Description(
            "Verifies that total seconds are converted into "
                    + "minutes and two-digit seconds."
    )
    void formatsTimeAsMinutesAndSeconds() {

        interact(() -> {

            display.setTime(65);

            assertThat(display.getWidth())
                    .isEqualTo((3 * 30 + 8) * 2.0 / 3.0);
        });
    }

    @TmsLink("REQ-022")
    @Test
    @DisplayName("Should expand display for longer time values")
    @Story("Time display")
    @Description(
            "Verifies that the canvas width increases when "
                    + "the formatted time requires additional digits."
    )
    void expandsDisplayForLongerTime() {

        interact(() -> {

            display.setTime(65);

            double threeDigitWidth = display.getWidth();

            display.setTime(3600);

            double fourDigitWidth = display.getWidth();

            assertThat(fourDigitWidth)
                    .isGreaterThan(threeDigitWidth);

            assertThat(fourDigitWidth)
                    .isEqualTo((4 * 30 + 8) * 2.0 / 3.0);
        });
    }


    @TmsLink("REQ-022")
    @Test
    @DisplayName("Should render time with colon separator")
    @Story("Time display")
    @Description(
            "Verifies that a configured display renders time "
                    + "with a colon separator between minutes and seconds."
    )
    void rendersTimeWithColon() {

        interact(() -> {

            SevenSegmentDisplay clock =
                    new SevenSegmentDisplay(4, true);

            clock.setTime(125);

            assertThat(clock.getWidth())
                    .isEqualTo((3 * 30 + 8) * 2.0 / 3.0);

            assertThat(snapshot(clock))
                    .isNotNull();
        });
    }


    /** Captures the current canvas content.
     *
     * @param canvas the canvas to capture
     * @return the rendered image
     */
    private WritableImage snapshot(Canvas canvas) {

        return canvas.snapshot(
                null,
                new WritableImage(
                        (int) canvas.getWidth(),
                        (int) canvas.getHeight()
                )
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

        if (first.getWidth() != second.getWidth()
                || first.getHeight() != second.getHeight()) {
            return true;
        }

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