package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** UI tests for {@link MainMenuView}.
 *
 * <p>Verifies menu initialization, difficulty selection,
 * action buttons, chart icon creation and user interactions.
 */
@Epic("Game")
@Feature("Main Menu")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class MainMenuViewTest extends ApplicationTest {

    /** Represents the main menu under test. */
    private MainMenuView menu;

    /** Stores the selected difficulty passed to the play callback. */
    private final AtomicReference<Difficulty> selectedDifficulty =
            new AtomicReference<>();

    /** Indicates whether the statistics callback was executed. */
    private final AtomicBoolean statisticsRequested =
            new AtomicBoolean(false);

    /** Initializes the JavaFX stage and creates the main menu. */
    @Override
    public void start(javafx.stage.Stage stage) {

        menu = new MainMenuView(
                selectedDifficulty::set,
                () -> statisticsRequested.set(true)
        );

        stage.setScene(
                new javafx.scene.Scene(menu)
        );

        stage.show();
    }

    @Test
    @DisplayName("Should initialize main menu")
    @Story("Menu initialization")
    @Description(
            "Verifies that the main menu contains all expected "
                    + "components and uses the correct layout configuration."
    )
    void initializesMainMenu() {

        assertThat(menu.getChildren()).hasSize(5);
        assertThat(menu.getAlignment())
                .isEqualTo(javafx.geometry.Pos.CENTER);
        assertThat(menu.getSpacing()).isEqualTo(18);

        assertThat(menu.getStyleClass())
                .contains("menu-root");
    }

    @Test
    @DisplayName("Should display application title")
    @Story("Menu initialization")
    @Description(
            "Verifies that the main menu displays the expected "
                    + "application title."
    )
    void displaysApplicationTitle() {

        Label title = lookup("#" + UiIds.MENU_TITLE)
                .queryAs(Label.class);

        assertThat(title.getText()).isEqualTo("Minesweeper");
        assertThat(title.getStyleClass())
                .contains("menu-title");
    }

    @Test
    @DisplayName("Should create difficulty selection buttons")
    @Story("Difficulty selection")
    @Description(
            "Verifies that a selection button is created "
                    + "for every available game difficulty."
    )
    void createsDifficultyButtons() {

        for (Difficulty difficulty : Difficulty.values()) {

            Button button = lookup(
                    "#" + UiIds.difficultyButton(difficulty)
            ).queryButton();

            assertThat(button).isNotNull();
            assertThat(button.getStyleClass())
                    .contains("difficulty-button");
        }
    }

    @Test
    @DisplayName("Should display difficulty information")
    @Story("Difficulty selection")
    @Description(
            "Verifies that each difficulty button displays "
                    + "its title, board size and time limit."
    )
    void displaysDifficultyInformation() {

        for (Difficulty difficulty : Difficulty.values()) {

            Button button = lookup(
                    "#" + UiIds.difficultyButton(difficulty)
            ).queryButton();

            HBox content = (HBox) button.getGraphic();

            assertThat(content.getChildren()).hasSize(2);

            Label name = (Label) content.getChildren().get(0);
            Label details = (Label) content.getChildren().get(1);

            assertThat(name.getText())
                    .isEqualTo(difficulty.getTitle());

            assertThat(details.getText())
                    .isEqualTo(
                            difficulty.getSize()
                                    + "×"
                                    + difficulty.getSize()
                                    + " · "
                                    + difficulty.getTimeMinutes()
                                    + " min"
                    );
        }
    }

    @Test
    @DisplayName("Should select game difficulty")
    @Story("Difficulty selection")
    @Description(
            "Verifies that activating a difficulty button "
                    + "adds the selected style."
    )
    void selectsGameDifficulty() {

        Difficulty difficulty = Difficulty.values()[0];

        Button button = lookup(
                "#" + UiIds.difficultyButton(difficulty)
        ).queryButton();

        interact(() -> button.fire());

        assertThat(button.getStyleClass())
                .contains("selected");
    }

    @Test
    @DisplayName("Should remove previous difficulty selection")
    @Story("Difficulty selection")
    @Description(
            "Verifies that activating another difficulty button "
                    + "removes the previous selection."
    )
    void removesPreviousDifficultySelection() {

        Difficulty[] difficulties = Difficulty.values();

        Button firstButton = lookup(
                "#" + UiIds.difficultyButton(difficulties[0])
        ).queryButton();

        Button secondButton = lookup(
                "#" + UiIds.difficultyButton(difficulties[1])
        ).queryButton();

        interact(() -> {
            firstButton.fire();
            secondButton.fire();
        });

        assertThat(firstButton.getStyleClass())
                .doesNotContain("selected");

        assertThat(secondButton.getStyleClass())
                .contains("selected");
    }

    @Test
    @DisplayName("Should create play button")
    @Story("Menu actions")
    @Description(
            "Verifies that the play button has the expected "
                    + "identifier, text and compact dimensions."
    )
    void createsPlayButton() {

        Button button = lookup("#" + UiIds.PLAY_BUTTON)
                .queryButton();

        assertThat(button.getText()).contains("Play Game");

        assertThat(button.getStyleClass())
                .contains("play-button", "compact");

        assertThat(button.getMinHeight()).isEqualTo(46);
        assertThat(button.getPrefHeight()).isEqualTo(46);
        assertThat(button.getMaxHeight()).isEqualTo(46);
    }

    @Test
    @DisplayName("Should create statistics button")
    @Story("Menu actions")
    @Description(
            "Verifies that the statistics button is created "
                    + "with the expected text and style."
    )
    void createsStatisticsButton() {

        Button button = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        assertThat(button.getText())
                .isEqualTo("View Statistics");

        assertThat(button.getStyleClass())
                .contains("stats-link-button");
    }

    @Test
    @DisplayName("Should create statistics chart icon")
    @Story("Menu actions")
    @Description(
            "Verifies that the statistics button contains "
                    + "three chart bars with the expected dimensions."
    )
    void createsStatisticsChartIcon() {

        Button button = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        HBox chartIcon = (HBox) button.getGraphic();

        assertThat(chartIcon.getChildren()).hasSize(3);

        double[] expectedHeights = {7, 13, 10};

        for (int i = 0; i < expectedHeights.length; i++) {

            Rectangle rectangle =
                    (Rectangle) chartIcon.getChildren().get(i);

            assertThat(rectangle.getWidth()).isEqualTo(4);
            assertThat(rectangle.getHeight())
                    .isEqualTo(expectedHeights[i]);

            assertThat(rectangle.getStyleClass())
                    .contains("stats-bar");

            assertThat(rectangle.getArcWidth()).isEqualTo(2);
            assertThat(rectangle.getArcHeight()).isEqualTo(2);
        }
    }

    @Test
    @DisplayName("Should create statistics chart bars")
    @Story("Menu actions")
    @Description(
            "Verifies that all chart bars are represented "
                    + "by JavaFX rectangles."
    )
    void createsStatisticsChartBars() {

        Button button = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        HBox chartIcon = (HBox) button.getGraphic();

        assertThat(chartIcon.getChildren())
                .allMatch(Rectangle.class::isInstance);
    }

    @Test
    @DisplayName("Should open statistics")
    @Story("Menu actions")
    @Description(
            "Verifies that activating the statistics button "
                    + "executes the supplied callback."
    )
    void opensStatistics() {

        Button button = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        interact(button::fire);

        assertThat(statisticsRequested.get()).isTrue();
    }

    @Test
    @DisplayName("Should not start game without selected difficulty")
    @Story("Game initialization")
    @Description(
            "Verifies that activating the play button without selecting "
                    + "a difficulty does not start the animation, invoke "
                    + "the game callback or disable action buttons."
    )
    void doesNotStartGameWithoutDifficulty() {

        Button playButton = lookup("#" + UiIds.PLAY_BUTTON)
                .queryButton();

        Button statsButton = lookup("#" + UiIds.STATISTICS_BUTTON)
                .queryButton();

        interact(playButton::fire);

        assertThat(selectedDifficulty.get()).isNull();
        assertThat(playButton.isDisabled()).isFalse();
        assertThat(statsButton.isDisabled()).isFalse();
    }

    @Test
    @DisplayName("Should ignore play action when button is disabled")
    @Story("Game initialization")
    @Description(
            "Verifies that activating an already disabled play button "
                    + "does not invoke the game initialization callback."
    )
    void ignoresPlayActionWhenButtonIsDisabled() {

        Button difficultyButton = lookup(
                "#" + UiIds.difficultyButton(Difficulty.EASY)
        ).queryButton();

        Button playButton = lookup("#" + UiIds.PLAY_BUTTON)
                .queryButton();

        interact(() -> {
            difficultyButton.fire();
            playButton.setDisable(true);
            playButton.fire();
        });

        assertThat(selectedDifficulty.get()).isNull();
        assertThat(playButton.isDisabled()).isTrue();
    }

    @Test
    @DisplayName("Should disable action buttons after starting game")
    @Story("Game initialization")
    @Description(
            "Verifies that activating the play button "
                    + "disables both action buttons."
    )
    void disablesActionButtonsAfterStartingGame() {

        Difficulty difficulty = Difficulty.values()[0];

        Button difficultyButton = lookup(
                "#" + UiIds.difficultyButton(difficulty)
        ).queryButton();

        Button playButton = lookup(
                "#" + UiIds.PLAY_BUTTON
        ).queryButton();

        Button statsButton = lookup(
                "#" + UiIds.STATISTICS_BUTTON
        ).queryButton();

        interact(() -> {
            difficultyButton.fire();
            playButton.fire();
        });

        assertThat(playButton.isDisabled()).isTrue();
        assertThat(statsButton.isDisabled()).isTrue();
    }

    @Test
    @DisplayName("Should start game with selected difficulty")
    @Story("Game initialization")
    @Description(
            "Verifies that selecting a difficulty and activating "
                    + "the play button starts the animation and invokes "
                    + "the game initialization callback with the selected difficulty."
    )
    void startsGameWithSelectedDifficulty() {

        Difficulty difficulty = Difficulty.values()[0];

        Button difficultyButton = lookup(
                "#" + UiIds.difficultyButton(difficulty)
        ).queryButton();

        Button playButton = lookup(
                "#" + UiIds.PLAY_BUTTON
        ).queryButton();

        interact(() -> {
            difficultyButton.fire();
            playButton.fire();
        });

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        WaitForAsyncUtils.waitForFxEvents();

        assertThat(selectedDifficulty.get())
                .isEqualTo(difficulty);

        assertThat(playButton.isDisabled()).isTrue();

        assertThat(lookup("#" + UiIds.STATISTICS_BUTTON)
                .queryButton().isDisabled()).isTrue();
    }

    @Test
    @DisplayName("Should preserve menu dimensions")
    @Story("Menu initialization")
    @Description(
            "Verifies that the main menu uses the expected "
                    + "minimum, preferred and maximum widths."
    )
    void configuresMenuDimensions() {

        assertThat(menu.getMinWidth()).isEqualTo(360);
        assertThat(menu.getPrefWidth()).isEqualTo(380);
        assertThat(menu.getMaxWidth()).isEqualTo(380);
    }

    @Test
    @DisplayName("Should throw exception when icon resource is missing")
    @Story("Menu initialization")
    @Description(
            "Verifies that loading the application icon "
                    + "throws an exception when the resource is missing."
    )
    void throwsExceptionWhenIconResourceIsMissing() {

        assertThatThrownBy(() -> MainMenuView.loadIcon(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("iconModern.png not found");
    }
}
