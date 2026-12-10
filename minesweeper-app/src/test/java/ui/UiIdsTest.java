package ui;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import model.Difficulty;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit tests for {@link UiIds}.
 *
 * <p>Verifies generation of stable, unique and CSS-friendly
 * identifiers for board cells, difficulty buttons and statistics.
 */
@Epic("Game")
@Feature("User Interface")
@Severity(SeverityLevel.MINOR)
@Tag("Unit")
class UiIdsTest {

    /** Verifies that cell identifiers contain column followed by row.
     */
    @Test
    @Story("Cell identifiers")
    @DisplayName("Should generate cell IDs using column and row")
    @Description(
            "Verifies that cell identifiers use the expected format "
                    + "with column followed by row."
    )
    void cellIdContainsColumnThenRow() {

        assertThat(UiIds.cell(3, 4)).isEqualTo("cell-3-4");
        assertThat(UiIds.cell(0, 0)).isEqualTo("cell-0-0");
    }

    /** Verifies that identifiers of different cells cannot collide
     * because of ambiguous coordinate concatenation.
     */
    @Test
    @Story("Cell identifiers")
    @DisplayName("Should generate distinct IDs for different cells")
    @Description(
            "Verifies that different coordinate pairs produce "
                    + "different cell identifiers, including pairs "
                    + "that could otherwise be confused."
    )
    void cellIdsOfNeighboursAreDifferent() {

        // "cell-1-12" and "cell-11-2" must not be confused
        assertThat(UiIds.cell(1, 12)).isNotEqualTo(UiIds.cell(11, 2));
        assertThat(UiIds.cell(1, 2)).isNotEqualTo(UiIds.cell(2, 1));
    }

    /** Verifies that difficulty-related identifiers are stable
     * and unique across all available difficulties.
     */
    @Test
    @Story("Difficulty identifiers")
    @DisplayName("Should generate stable and distinct difficulty IDs")
    @Description(
            "Verifies the expected difficulty button identifier "
                    + "and uniqueness of all difficulty and statistics IDs."
    )
    void difficultyIdsAreStableAndDistinct() {

        assertThat(UiIds.difficultyButton(Difficulty.EASY))
                .isEqualTo("difficulty-easy");

        List<String> ids = new ArrayList<>();

        for (Difficulty difficulty : Difficulty.values()) {
            ids.add(UiIds.difficultyButton(difficulty));
            ids.add(UiIds.statsWins(difficulty));
            ids.add(UiIds.statsLosses(difficulty));
            ids.add(UiIds.statsBestTime(difficulty));
        }

        assertThat(ids).doesNotHaveDuplicates();
    }

    /** Verifies that statistics identifiers contain the difficulty name.
     */
    @Test
    @Story("Statistics identifiers")
    @DisplayName("Should include difficulty name in statistics IDs")
    @Description(
            "Verifies the expected identifiers for wins, losses "
                    + "and best time statistics."
    )
    void statisticsIdsUseDifficultyName() {

        assertThat(UiIds.statsWins(Difficulty.HARD))
                .isEqualTo("stats-hard-wins");
        assertThat(UiIds.statsLosses(Difficulty.HARD))
                .isEqualTo("stats-hard-losses");
        assertThat(UiIds.statsBestTime(Difficulty.HARD))
                .isEqualTo("stats-hard-best");
    }

    /** Verifies that difficulty identifiers do not depend
     * on the JVM default locale.
     */
    @Test
    @Story("Locale independence")
    @DisplayName("Should generate IDs independently of default locale")
    @Description(
            "Verifies that difficulty identifiers remain stable "
                    + "when the default locale is changed to Turkish."
    )
    void idsDoNotDependOnDefaultLocale() {

        Locale original = Locale.getDefault();

        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));

            assertThat(UiIds.difficultyButton(Difficulty.MEDIUM))
                    .isEqualTo("difficulty-medium");
        } finally {
            Locale.setDefault(original);
        }
    }

    /** Verifies that all public static string identifiers are unique
     * and follow the expected CSS-friendly naming convention.
     *
     * @throws IllegalAccessException if a field cannot be accessed
     */
    @Test
    @Story("Fixed identifiers")
    @DisplayName("Should provide unique CSS-friendly fixed IDs")
    @Description(
            "Verifies that all public static string identifiers "
                    + "are unique and match the lowercase, "
                    + "dash-separated CSS identifier convention."
    )
    void allFixedIdsAreUniqueAndCssFriendly() throws IllegalAccessException {

        List<String> ids = new ArrayList<>();

        for (Field field : UiIds.class.getDeclaredFields()) {
            if (Modifier.isPublic(field.getModifiers())
                    && Modifier.isStatic(field.getModifiers())
                    && field.getType() == String.class) {
                ids.add((String) field.get(null));
            }
        }

        assertThat(ids).isNotEmpty().doesNotHaveDuplicates();
        // lookup("#id") needs plain lowercase ids with dashes
        assertThat(ids).allMatch(id -> id.matches("[a-z]+(-[a-z0-9]+)*"));
    }
}

