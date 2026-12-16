package support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.io.TempDir;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import ui.MinesweeperApp;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;

/** Base class for tests that run the real application.
 *
 * <p>Nothing is replaced: the real {@link MinesweeperApp} is started, with
 * the real controller, random bomb placement, JavaFX clock and
 * {@code JsonStatsRepository}. The only thing redirected is the location of
 * the statistics file: it is set through the production system property
 * {@code minesweeper.stats.path} to a temporary directory, so tests never
 * touch the developer's real statistics.
 *
 * <p>Subclasses interact with the application only through the UI
 * (real mouse clicks via {@code clickOn}) and observe the result through
 * the UI and through the statistics file on disk.
 */
public abstract class RealAppTestBase extends ApplicationTest {

    /** System property that selects the statistics file (see
     * {@code MinesweeperApp}). */
    private static final String STATS_PATH_PROPERTY =
            "minesweeper.stats.path";

    /** Maximum time to wait for a UI condition. */
    private static final int WAIT_SECONDS = 15;

    /** Consecutive unchanged window readings (50 ms apart) that count
     * as "the window has stopped moving". */
    private static final int SETTLE_STABLE_READS = 6;

    /** Time to wait for the effect of one click. */
    private static final int EFFECT_WAIT_MILLIS = 2500;

    /** Attempts for a repeatable click before the test fails. */
    private static final int CLICK_ATTEMPTS = 3;

    /** Temporary directory that holds the statistics file. */
    @TempDir
    Path tempDir;

    /** Statistics file used by the application under test. */
    protected Path statsFile;

    /** Window of the currently running application instance. */
    protected volatile Stage stage;

    /** Value of the system property before the test, or null. */
    private String previousStatsPath;

    /** Starts the real application with a temporary statistics file.
     *
     * @param primaryStage primary stage provided by TestFX
     */
    @Override
    public void start(Stage primaryStage) {
        statsFile = tempDir.resolve("statistics.json");

        previousStatsPath = System.getProperty(STATS_PATH_PROPERTY);
        System.setProperty(STATS_PATH_PROPERTY, statsFile.toString());

        stage = primaryStage;
        new MinesweeperApp().start(primaryStage);
    }

    /** Closes every window and restores the system property. */
    @AfterEach
    void closeApplicationAndRestoreProperty() {
        interact(() -> new ArrayList<>(Window.getWindows())
                .forEach(Window::hide));

        if (previousStatsPath == null) {
            System.clearProperty(STATS_PATH_PROPERTY);
        } else {
            System.setProperty(STATS_PATH_PROPERTY, previousStatsPath);
        }
    }

    /** Simulates closing and starting the application again.
     *
     * <p>A new application instance is started on a new window
     * <em>before</em> the old one is closed, so the JavaFX toolkit
     * never sees "last window closed". The new instance reads the same
     * statistics file from disk.
     */
    protected void restartApplication() {
        Stage old = stage;

        interact(() -> {
            Stage next = new Stage();
            new MinesweeperApp().start(next);
            stage = next;
            old.close();
        });

        WaitForAsyncUtils.waitForFxEvents();
        settle();
    }

    /** Waits until the condition holds, failing the test on timeout.
     *
     * @param what description used in the failure message
     * @param condition condition to wait for
     */
    protected void awaitTrue(String what, BooleanSupplier condition) {
        try {
            WaitForAsyncUtils.waitFor(
                    WAIT_SECONDS,
                    TimeUnit.SECONDS,
                    condition::getAsBoolean
            );
        } catch (TimeoutException e) {
            throw new AssertionError(
                    "Timed out waiting for: " + what,
                    e
            );
        }
    }

    /** Waits until a node with the given identifier exists.
     *
     * @param id JavaFX node identifier
     */
    protected void awaitNode(String id) {
        awaitTrue("node #" + id, () -> isPresent(id));
        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Tells whether a node with the given identifier exists.
     *
     * @param id JavaFX node identifier
     * @return true if the node is in the scene graph
     */
    protected boolean isPresent(String id) {
        return lookup("#" + id).tryQuery().isPresent();
    }

    /** Tells whether a node with the given identifier is visible.
     *
     * @param id JavaFX node identifier
     * @return true if the node exists and is visible
     */
    protected boolean isVisible(String id) {
        return lookup("#" + id).tryQuery()
                .filter(Node::isVisible)
                .isPresent();
    }

    /** Clicks a node with a real mouse click and lets the UI settle.
     *
     * @param id JavaFX node identifier
     */
    protected void click(String id) {
        clickOn("#" + id);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Waits until the window stops moving and resizing.
     *
     * <p>The application resizes and re-centres its window after every
     * screen change, and some platforms (notably macOS) apply this
     * asynchronously. A real mouse click computed against stale window
     * coordinates would land on the wrong spot.
     */
    protected void settle() {
        double[] last = new double[4];
        int[] stableReads = {0};

        awaitTrue("window geometry to stabilize", () -> {
            Stage s = stage;
            double[] now = {s.getX(), s.getY(), s.getWidth(), s.getHeight()};

            if (Arrays.equals(now, last)) {
                stableReads[0]++;
            } else {
                stableReads[0] = 0;
                System.arraycopy(now, 0, last, 0, now.length);
            }

            WaitForAsyncUtils.sleep(50, TimeUnit.MILLISECONDS);

            return stableReads[0] >= SETTLE_STABLE_READS;
        });

        WaitForAsyncUtils.waitForFxEvents();
    }

    /** Clicks a node with a real mouse click and waits for its effect.
     * If the effect does not appear, the click is repeated, and the test
     * fails with diagnostics after the last attempt.
     *
     * <p>Use only for clicks that are safe to repeat: a click that did
     * not take effect must have changed nothing.
     *
     * @param id JavaFX node identifier
     * @param effect condition that holds once the click has worked
     */
    protected void clickUntil(String id, BooleanSupplier effect) {
        for (int attempt = 1; attempt <= CLICK_ATTEMPTS; attempt++) {
            settle();
            clickOn("#" + id);

            long deadline = System.nanoTime()
                    + TimeUnit.MILLISECONDS.toNanos(EFFECT_WAIT_MILLIS);

            do {
                WaitForAsyncUtils.waitForFxEvents();

                if (effect.getAsBoolean()) {
                    return;
                }

                WaitForAsyncUtils.sleep(100, TimeUnit.MILLISECONDS);
            } while (System.nanoTime() < deadline);
        }

        throw new AssertionError(
                "Click on #" + id + " had no effect after "
                        + CLICK_ATTEMPTS + " attempts. " + describe(id)
                        + ". If the mouse pointer moves but nothing is"
                        + " clicked, the OS blocks synthetic clicks:"
                        + " on macOS grant Accessibility access to the"
                        + " application that runs the tests (IDE or"
                        + " terminal) and restart it."
        );
    }

    /** Describes where a node and the window are, for failure messages.
     *
     * @param id JavaFX node identifier
     * @return window and node geometry in screen coordinates
     */
    private String describe(String id) {
        Stage s = stage;
        Node node = lookup("#" + id).tryQuery().orElse(null);
        String where = "node not found";

        if (node != null) {
            Bounds b = node.localToScreen(node.getBoundsInLocal());
            where = "node screen bounds=" + b
                    + ", visible=" + node.isVisible()
                    + ", disabled=" + node.isDisabled();
        }

        return String.format(
                "Window x=%.0f y=%.0f w=%.0f h=%.0f focused=%s; %s",
                s.getX(), s.getY(), s.getWidth(), s.getHeight(),
                s.isFocused(), where
        );
    }

    /** Reads and parses the statistics file written by the application.
     *
     * @return parsed JSON document
     */
    protected JsonNode readStatsFile() {
        try {
            return new ObjectMapper().readTree(Files.readAllBytes(statsFile));
        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Cannot read statistics file " + statsFile,
                    e
            );
        }
    }
}
