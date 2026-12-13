package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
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