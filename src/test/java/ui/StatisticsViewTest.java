package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import stats.DifficultyStats;
import stats.StatsRepository;

import java.util.OptionalInt;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** UI tests for {@link StatisticsView}.
 *
 * <p>Verifies statistics initialization, table rendering,
 * time formatting, navigation and statistics reset operations.
 */
@Epic("Game")
@Feature("Statistics")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class StatisticsViewTest extends ApplicationTest {

    /** Represents the primary application stage. */
    private Stage stage;

    /** Represents the statistics repository. */
    private StatsRepository stats;

    /** Represents the statistics view under test. */
    private StatisticsView view;

    /** Determines whether the reset operation is confirmed. */
    private final AtomicBoolean confirmReset = new AtomicBoolean(false);

    /** Indicates whether the back action was executed. */
    private final AtomicBoolean backRequested = new AtomicBoolean(false);

    /** Initializes the JavaFX stage and statistics view. */
    @Override
    public void start(Stage primaryStage) {

        stage = primaryStage;
        stats = mock(StatsRepository.class);

        configureStatistics();

        view = new StatisticsView(
                stats,
                () -> backRequested.set(true),
                confirmReset::get
        );

        stage.setScene(new javafx.scene.Scene(view));
        stage.show();
    }

    /** Configures mock statistics for every difficulty level. */
    private void configureStatistics() {

        DifficultyStats entry = mock(DifficultyStats.class);

        when(entry.wins()).thenReturn(5);
        when(entry.losses()).thenReturn(2);
        when(entry.bestTimeSeconds())
                .thenReturn(OptionalInt.of(125));

        for (Difficulty difficulty : Difficulty.values()) {
            when(stats.get(difficulty)).thenReturn(entry);
        }
    }

    @Test
    @DisplayName("Should initialize statistics view")
    @Story("Statistics initialization")
    @Description(
            "Verifies that the statistics view is initialized "
                    + "with the expected layout and CSS identifier."
    )
    void initializesStatisticsView() {

        assertThat(view.getId())
                .isEqualTo(UiIds.STATISTICS_VIEW);

        assertThat(view.getStyleClass())
                .contains("menu-root");

        assertThat(view.getAlignment())
                .isEqualTo(javafx.geometry.Pos.CENTER);

        assertThat(view.getSpacing()).isEqualTo(20);

        assertThat(view.getChildren()).hasSize(3);
    }

    @Test
    @DisplayName("Should display statistics title")
    @Story("Statistics initialization")
    @Description(
            "Verifies that the statistics screen displays "
                    + "the expected title."
    )
    void displaysStatisticsTitle() {

        Label title = (Label) view.getChildren().get(0);

        assertThat(title.getText()).isEqualTo("Statistics");
        assertThat(title.getStyleClass())
                .contains("statistics-title");
    }

    @Test
    @DisplayName("Should create statistics card")
    @Story("Statistics table")
    @Description(
            "Verifies that the statistics card contains "
                    + "a correctly initialized table."
    )
    void createsStatisticsCard() {

        VBox card = (VBox) view.getChildren().get(1);

        assertThat(card.getStyleClass())
                .contains("statistics-card");

        assertThat(card.getAlignment())
                .isEqualTo(javafx.geometry.Pos.CENTER);

        assertThat(card.getChildren())
                .hasSize(1)
                .first()
                .isInstanceOf(GridPane.class);
    }

    @Test
    @DisplayName("Should create statistics table headers")
    @Story("Statistics table")
    @Description(
            "Verifies that the statistics table contains "
                    + "all four expected column headers."
    )
    void createsStatisticsTableHeaders() {

        GridPane table = getTable();

        String[] expectedHeaders = {
                "Difficulty",
                "Wins",
                "Losses",
                "Best time"
        };

        for (int column = 0; column < expectedHeaders.length; column++) {

            Label header = findCell(table, column, 0);

            assertThat(header.getText())
                    .isEqualTo(expectedHeaders[column]);

            assertThat(header.getStyleClass())
                    .contains("statistics-cell", "header");
        }
    }

    @Test
    @DisplayName("Should display statistics for every difficulty")
    @Story("Statistics table")
    @Description(
            "Verifies that the table contains a separate row "
                    + "for every available difficulty level."
    )
    void displaysStatisticsForEveryDifficulty() {

        GridPane table = getTable();

        assertThat(table.getChildren())
                .hasSize((Difficulty.values().length + 1) * 4);

        for (int row = 1; row <= Difficulty.values().length; row++) {

            Difficulty difficulty = Difficulty.values()[row - 1];

            assertThat(findCell(table, 0, row).getText())
                    .isEqualTo(difficulty.getTitle());

            assertThat(findCell(table, 1, row).getText())
                    .isEqualTo("5");

            assertThat(findCell(table, 2, row).getText())
                    .isEqualTo("2");

            assertThat(findCell(table, 3, row).getText())
                    .isEqualTo("2:05");
        }
    }

    @Test
    @DisplayName("Should assign statistics identifiers")
    @Story("Statistics table")
    @Description(
            "Verifies that wins, losses and best time labels "
                    + "receive unique identifiers for every difficulty."
    )
    void assignsStatisticsIdentifiers() {

        for (Difficulty difficulty : Difficulty.values()) {

            assertThat(findNode(UiIds.statsWins(difficulty)))
                    .isInstanceOf(Label.class);

            assertThat(findNode(UiIds.statsLosses(difficulty)))
                    .isInstanceOf(Label.class);

            assertThat(findNode(UiIds.statsBestTime(difficulty)))
                    .isInstanceOf(Label.class);
        }
    }

    @Test
    @DisplayName("Should display formatted best time")
    @Story("Statistics table")
    @Description(
            "Verifies that the best time is displayed "
                    + "in minutes and seconds format."
    )
    void displaysFormattedBestTime() {

        for (Difficulty difficulty : Difficulty.values()) {

            Label bestTime = (Label) findNode(
                    UiIds.statsBestTime(difficulty)
            );

            assertThat(bestTime.getText()).isEqualTo("2:05");
        }
    }

    @Test
    @DisplayName("Should display unavailable best time")
    @Story("Statistics table")
    @Description(
            "Verifies that an unavailable best time "
                    + "is represented by an em dash."
    )
    void displaysUnavailableBestTime() {

        DifficultyStats entry = mock(DifficultyStats.class);

        when(entry.wins()).thenReturn(0);
        when(entry.losses()).thenReturn(0);
        when(entry.bestTimeSeconds())
                .thenReturn(OptionalInt.empty());

        for (Difficulty difficulty : Difficulty.values()) {
            when(stats.get(difficulty)).thenReturn(entry);
        }

        interact(() -> {
            StatisticsView updatedView = new StatisticsView(
                    stats,
                    () -> { },
                    () -> false
            );

            stage.getScene().setRoot(updatedView);

            for (Difficulty difficulty : Difficulty.values()) {

                Label bestTime = (Label) updatedView.lookup(
                        "#" + UiIds.statsBestTime(difficulty)
                );

                assertThat(bestTime.getText()).isEqualTo("—");
            }
        });
    }

    @Test
    @DisplayName("Should create navigation buttons")
    @Story("Navigation")
    @Description(
            "Verifies that the back and reset buttons "
                    + "are created with the expected text and styles."
    )
    void createsNavigationButtons() {

        Button backButton = lookup(
                "#" + UiIds.STATISTICS_BACK_BUTTON
        ).queryButton();

        Button resetButton = lookup(
                "#" + UiIds.STATISTICS_RESET_BUTTON
        ).queryButton();

        assertThat(backButton.getText())
                .isEqualTo("←   Back to menu");

        assertThat(backButton.getStyleClass())
                .contains("back-button");

        assertThat(resetButton.getText())
                .isEqualTo("Reset statistics");

        assertThat(resetButton.getStyleClass())
                .contains("stats-link-button");
    }

    @Test
    @DisplayName("Should execute back action")
    @Story("Navigation")
    @Description(
            "Verifies that activating the back button "
                    + "executes the navigation callback."
    )
    void executesBackAction() {

        Button backButton = lookup(
                "#" + UiIds.STATISTICS_BACK_BUTTON
        ).queryButton();

        interact(backButton::fire);

        assertThat(backRequested.get()).isTrue();
    }

    @Test
    @DisplayName("Should cancel statistics reset")
    @Story("Statistics reset")
    @Description(
            "Verifies that declining reset confirmation "
                    + "does not delete stored statistics."
    )
    void cancelsStatisticsReset() {

        confirmReset.set(false);

        Button resetButton = lookup(
                "#" + UiIds.STATISTICS_RESET_BUTTON
        ).queryButton();

        interact(resetButton::fire);

        verify(stats, times(0)).reset();
    }

    @Test
    @DisplayName("Should reset statistics after confirmation")
    @Story("Statistics reset")
    @Description(
            "Verifies that confirming reset clears the repository "
                    + "and refreshes the statistics table."
    )
    void resetsStatisticsAfterConfirmation() {

        confirmReset.set(true);

        Button resetButton = lookup(
                "#" + UiIds.STATISTICS_RESET_BUTTON
        ).queryButton();

        interact(resetButton::fire);

        verify(stats).reset();

        for (Difficulty difficulty : Difficulty.values()) {
            verify(stats, times(2)).get(difficulty);
        }
    }

    @Test
    @DisplayName("Should preserve statistics when reset is cancelled")
    @Story("Statistics reset")
    @Description(
            "Verifies that cancelling the reset leaves "
                    + "the displayed statistics unchanged."
    )
    void preservesStatisticsWhenResetIsCancelled() {

        clickOn("#" + UiIds.STATISTICS_RESET_BUTTON);

        for (Difficulty difficulty : Difficulty.values()) {

            Label wins = (Label) findNode(
                    UiIds.statsWins(difficulty)
            );

            assertThat(wins.getText()).isEqualTo("5");
        }
    }

    /** Returns the statistics table from the view. 
     *
     * @return current statistics grid
     */
    private GridPane getTable() {

        VBox card = (VBox) view.getChildren().get(1);

        return (GridPane) card.getChildren().get(0);
    }

    /** Finds a statistics cell by its grid coordinates.
     *
     * @param table statistics grid
     * @param column column index
     * @param row row index
     * @return label located at the specified coordinates
     */
    private Label findCell(GridPane table, int column, int row) {

        return table.getChildren().stream()
                .filter(node ->
                        GridPane.getColumnIndex(node) != null
                                && GridPane.getRowIndex(node) != null
                                && GridPane.getColumnIndex(node) == column
                                && GridPane.getRowIndex(node) == row
                )
                .map(Label.class::cast)
                .findFirst()
                .orElseThrow();
    }

    /** Finds a node by its identifier.
     *
     * @param id node identifier
     * @return matching JavaFX node
     */
    private javafx.scene.Node findNode(String id) {

        return lookup("#" + id).query();
    }
}
