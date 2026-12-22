package stats;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Difficulty;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests verifying the application's behavior when
 * the statistics JSON file contains partially invalid data.
 * Ensures that invalid statistics entries do not affect
 * valid entries belonging to other difficulty levels.
 */
@Epic("Game")
@Feature("Statistics")
@Story("Acceptance criteria")
@Severity(SeverityLevel.NORMAL)
@Tag("Integration")
class JsonStatsPartialDataAcceptanceTest {

    /** Temporary directory used for test files. */
    @TempDir
    Path dir;

    @TmsLink("REQ-051")
    @Test
    @DisplayName("AC-1, AC-2: an invalid Hard entry leaves the other four levels unchanged")
    void invalidHardEntry() throws IOException {
        Path file = dir.resolve("statistics.json");
        Files.writeString(file, """
                {"version":1,"stats":{
                  "EASY":{"wins":1,"losses":2,"bestTimeSeconds":10},
                  "MEDIUM":{"wins":3,"losses":4,"bestTimeSeconds":20},
                  "HARD":{"wins":"abc","losses":0},
                  "EXPERT":{"wins":5,"losses":6,"bestTimeSeconds":30},
                  "GOD":{"wins":7,"losses":8,"bestTimeSeconds":40}}}
                """);

        JsonStatsRepository repository = new JsonStatsRepository(file);

        assertThat(repository.get(Difficulty.EASY).wins()).isEqualTo(1);
        assertThat(repository.get(Difficulty.MEDIUM).losses()).isEqualTo(4);
        assertThat(repository.get(Difficulty.EXPERT).bestTimeSeconds()).hasValue(30);
        assertThat(repository.get(Difficulty.GOD).wins()).isEqualTo(7);
        assertThat(repository.get(Difficulty.HARD)).isEqualTo(DifficultyStats.EMPTY);
    }
}
