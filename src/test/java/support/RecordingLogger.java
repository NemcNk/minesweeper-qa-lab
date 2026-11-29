package support;

import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/** Test implementation of {@link System.Logger}.
 *
 * <p>Captures log messages in memory instead of printing them,
 * allowing tests to verify logging behavior and error handling.
 *
 * <p>Each recorded entry contains the log level and message
 * in the format {@code LEVEL message}.
 */
public final class RecordingLogger implements System.Logger {

    /** Recorded log messages in the order they were received. */
    public final List<String> lines = new ArrayList<>();

    /** Returns the logger name.
     *
     * @return {@code test}
     */
    @Override
    public String getName() {
        return "test";
    }

    /** Indicates whether the specified log level is enabled.
     *
     * <p>All levels are enabled to ensure that tests capture
     * every log message.
     *
     * @param level requested logging level
     * @return always {@code true}
     */
    @Override
    public boolean isLoggable(Level level) {
        return true;
    }

    /** Records a log message with an optional resource bundle
     * and throwable.
     *
     * <p>The resource bundle and throwable are intentionally
     * not included in the recorded output.
     *
     * @param level log level
     * @param bundle resource bundle associated with the message
     * @param msg log message
     * @param thrown associated throwable
     */
    @Override
    public void log(Level level, ResourceBundle bundle,
                    String msg, Throwable thrown) {
        lines.add(level + " " + msg);
    }

    /** Records a formatted log message and its parameters.
     *
     * <p>The original format string is stored without formatting.
     *
     * @param level log level
     * @param bundle resource bundle associated with the message
     * @param format message format string
     * @param params formatting parameters
     */
    @Override
    public void log(Level level, ResourceBundle bundle,
                    String format, Object... params) {
        lines.add(level + " " + format);
    }
}
