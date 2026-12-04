package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.StrokeLineCap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.assertj.core.api.Assertions.assertThat;

/** UI tests for {@link MineIcon}.
 *
 * <p>Verifies icon structure, spike geometry, decorative elements,
 * colors, stroke configuration and scaling behavior.
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.MINOR)
@Tag("UI")
class MineIconTest extends ApplicationTest {

    /**
     * Represents the mine icon under test.
     */
    private MineIcon mineIcon;

    /**
     * Initializes the JavaFX stage and creates the icon.
     */
    @Override
    public void start(javafx.stage.Stage stage) {

        mineIcon = new MineIcon(40);

        stage.setScene(
                new javafx.scene.Scene(
                        new javafx.scene.layout.StackPane(mineIcon)
                )
        );

        stage.show();
    }

    @Test
    @DisplayName("Should initialize mine icon")
    @Story("Icon initialization")
    @Description(
            "Verifies that the mine icon is initialized "
                    + "as a Group containing all expected visual elements."
    )
    void initializesMineIcon() {

        assertThat(mineIcon)
                .isNotNull();

        assertThat(mineIcon.getChildren())
                .hasSize(18);
    }

    @Test
    @DisplayName("Should contain ten decorative spikes")
    @Story("Icon structure")
    @Description(
            "Verifies that the mine icon contains ten Line elements "
                    + "representing its decorative spikes."
    )
    void containsTenSpikes() {

        assertThat(mineIcon.getChildren())
                .filteredOn(Line.class::isInstance)
                .hasSize(11);
    }

    @Test
    @DisplayName("Should contain seven circular elements")
    @Story("Icon structure")
    @Description(
            "Verifies that the mine icon contains one central body "
                    + "and six decorative circular dots."
    )
    void containsSevenCircles() {

        assertThat(mineIcon.getChildren())
                .filteredOn(Circle.class::isInstance)
                .hasSize(7);
    }

    @Test
    @DisplayName("Should configure central mine body")
    @Story("Icon appearance")
    @Description(
            "Verifies the position, radius and fill color "
                    + "of the central circular mine body."
    )
    void configuresCentralBody() {

        Circle body = mineIcon.getChildren()
                .stream()
                .filter(Circle.class::isInstance)
                .map(Circle.class::cast)
                .findFirst()
                .orElseThrow();

        assertThat(body.getCenterX())
                .isEqualTo(50);

        assertThat(body.getCenterY())
                .isEqualTo(50);

        assertThat(body.getRadius())
                .isEqualTo(29);

        assertThat(body.getFill())
                .isEqualTo(Color.web("#2980b9"));
    }


    @Test
    @DisplayName("Should configure decorative dots")
    @Story("Icon appearance")
    @Description(
            "Verifies that all six decorative dots have "
                    + "the expected radius, positions and fill color."
    )
    void configuresDecorativeDots() {

        assertThat(mineIcon.getChildren())
                .filteredOn(Circle.class::isInstance)
                .extracting(Circle.class::cast)
                .filteredOn(circle -> circle.getRadius() == 4.5)
                .hasSize(6)
                .allSatisfy(circle -> {
                    assertThat(circle.getFill())
                            .isEqualTo(Color.web("#243246"));
                });
    }


    @Test
    @DisplayName("Should configure horizontal center bar")
    @Story("Icon appearance")
    @Description(
            "Verifies the horizontal bar position, stroke width, "
                    + "color and rounded line cap."
    )
    void configuresHorizontalBar() {

        Line bar = mineIcon.getChildren()
                .stream()
                .filter(Line.class::isInstance)
                .map(Line.class::cast)
                .reduce((first, second) -> second)
                .orElseThrow();

        assertThat(bar.getStartX())
                .isEqualTo(10);

        assertThat(bar.getStartY())
                .isEqualTo(50);

        assertThat(bar.getEndX())
                .isEqualTo(90);

        assertThat(bar.getEndY())
                .isEqualTo(50);

        assertThat(bar.getStrokeWidth())
                .isEqualTo(2.5);

        assertThat(bar.getStroke())
                .isEqualTo(Color.web("#4a5a6a"));

        assertThat(bar.getStrokeLineCap())
                .isEqualTo(StrokeLineCap.ROUND);
    }

    @Test
    @DisplayName("Should configure spike line appearance")
    @Story("Icon appearance")
    @Description(
            "Verifies that all spike lines use the expected "
                    + "stroke width and rounded line caps."
    )
    void configuresSpikeAppearance() {

        assertThat(mineIcon.getChildren())
                .filteredOn(Line.class::isInstance)
                .extracting(Line.class::cast)
                .filteredOn(line -> line.getStrokeWidth() == 5)
                .hasSize(10);

        assertThat(mineIcon.getChildren())
                .filteredOn(Line.class::isInstance)
                .extracting(Line.class::cast)
                .allSatisfy(line ->
                        assertThat(line.getStrokeLineCap())
                                .isEqualTo(StrokeLineCap.ROUND)
                );
    }

    @Test
    @DisplayName("Should scale icon according to cell size")
    @Story("Icon scaling")
    @Description(
            "Verifies that the horizontal and vertical scale "
                    + "are calculated from the supplied cell size."
    )
    void scalesIconAccordingToCellSize() {

        assertThat(mineIcon.getScaleX())
                .isEqualTo(40 * 0.0095);

        assertThat(mineIcon.getScaleY())
                .isEqualTo(40 * 0.0095);
    }

    @Test
    @DisplayName("Should initialize icon with zero scale")
    @Story("Icon scaling")
    @Description(
            "Verifies that a zero cell size results in "
                    + "zero horizontal and vertical scaling."
    )
    void initializesIconWithZeroScale() {

        interact(() -> {

            MineIcon icon = new MineIcon(0);

            assertThat(icon.getScaleX())
                    .isZero();

            assertThat(icon.getScaleY())
                    .isZero();
        });
    }

    @Test
    @DisplayName("Should preserve proportions for different cell sizes")
    @Story("Icon scaling")
    @Description(
            "Verifies that icons created for different cell sizes "
                    + "use the same uniform scaling factor."
    )
    void preservesProportionsForDifferentCellSizes() {

        interact(() -> {

            MineIcon small = new MineIcon(20);
            MineIcon large = new MineIcon(80);

            assertThat(large.getScaleX())
                    .isEqualTo(small.getScaleX() * 4);

            assertThat(large.getScaleY())
                    .isEqualTo(small.getScaleY() * 4);
        });
    }
}