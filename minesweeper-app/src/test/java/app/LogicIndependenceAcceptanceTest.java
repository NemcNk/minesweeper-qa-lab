package app;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.TmsLink;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Acceptance tests verifying the independence of game logic
 * and statistics from graphical user interface and display technologies.
 * Ensures that core application packages and their tests do not depend
 * on JavaFX, AWT, Swing, UI components, or TestFX libraries.
 */
@Epic("Game")
@Feature("Maintainability")
@Story("Acceptance criteria")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class LogicIndependenceAcceptanceTest {

    @TmsLink("REQ-061")
    @Test
    @DisplayName("AC-1: logic packages and their tests use no graphics toolkit")
    void logicDoesNotUseToolkit() throws IOException {
        for (String root : List.of("src/main/java", "src/test/java")) {
            for (String name : List.of("core", "model", "session", "stats", "logging")) {
                try (Stream<Path> files = Files.walk(Path.of(root, name))) {
                    for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                        assertThat(Files.readString(file))
                                .as(file.toString())
                                .doesNotContainPattern("(?m)^import\\s+(static\\s+)?(javafx|java\\.awt|javax\\.swing|ui|org\\.testfx)\\.");
                    }
                }
            }
        }
    }
}
