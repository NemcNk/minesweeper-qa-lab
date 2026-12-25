package stats;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import model.Difficulty;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.FileAlreadyExistsException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;

/** A statistics repository that stores game results in a JSON file.
 *
 * <p>The file uses the following format (version 1):
 * <pre>
 * {
 *   "version" : 1,
 *   "stats" : {
 *     "EASY" : { "wins" : 3, "losses" : 1, "bestTimeSeconds" : 30 }
 *   }
 * }
 * </pre>
 *
 * <p>The file is loaded once when the repository is created and updated
 * after every recorded result. If the file is corrupted, it is moved to
 * a timestamped backup. Existing backups are never overwritten.
 * Unsupported format versions are preserved.
 * Save failures are logged without interrupting the game.
 */
public final class JsonStatsRepository implements StatsRepository {

    /** Name of the logger used for statistics repository operations. */
    private static final String LOGGER_NAME = "minesweeper.stats";

    /** Current version of the JSON statistics file format. */
    private static final int FORMAT_VERSION = 1;

    /** Timestamp format used for corrupted file backups. */
    private static final DateTimeFormatter BACKUP_TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    /** Indicates that the existing file uses an unsupported format. */
    private boolean unsupportedFormat;

    /** Logger used to report loading and saving errors. */
    private final System.Logger log;

    /** Absolute path to the JSON statistics file. */
    private final Path file;

    /** Directory containing the JSON statistics file. */
    private final Path directory;

    /** Jackson object mapper used to read and write JSON data. */
    private final ObjectMapper mapper = new ObjectMapper();

    /** Statistics indexed by difficulty level. */
    private final Map<Difficulty, DifficultyStats> stats =
            new EnumMap<>(Difficulty.class);

    /** Filesystem operations used by the repository. */
    private final StatsFileOperations fileOperations;

    /** Indicates that a statistics file uses an unsupported format version.
     *
     * <p>This exception must not trigger corrupted-file recovery.
     */
    private static final class UnsupportedStatsVersionException
            extends RuntimeException {

        private UnsupportedStatsVersionException(String message) {
            super(message);
        }
    }

    /** Creates a repository and loads statistics from the specified file.
     *
     * @param file path to the JSON file, created on the first save
     */
    public JsonStatsRepository(Path file) {
        this(file, System.getLogger(LOGGER_NAME));
    }

    /** Creates a repository using the specified logger.
     *
     * <p>This constructor has package-private visibility to allow tests
     * to provide a recording logger.
     *
     * @param file path to the JSON statistics file
     * @param log logger used to report loading and saving errors
     */
    JsonStatsRepository(Path file, System.Logger log) {
        this(file, log, new NioStatsFileOperations());
    }

    /** Creates a repository using the specified logger and file operations.
     *
     * <p>This constructor allows tests to simulate filesystem failures.
     *
     * @param file path to the JSON statistics file
     * @param log logger used to report loading and saving errors
     * @param fileOperations filesystem operations implementation
     * @throws NullPointerException if any argument is null
     * @throws IllegalArgumentException if the path has no parent directory
     */
    JsonStatsRepository(
            Path file,
            System.Logger log,
            StatsFileOperations fileOperations
    ) {
        this.log = Objects.requireNonNull(log);
        this.fileOperations = Objects.requireNonNull(fileOperations);

        Path absolute = Objects.requireNonNull(file).toAbsolutePath();
        Path parent = absolute.getParent();

        if (parent == null) {
            throw new IllegalArgumentException(
                    "Not a file path: " + file
            );
        }

        this.file = absolute;
        this.directory = parent;

        load();
    }

    /** Returns the default location of the statistics file.
     *
     * <p>The file is stored at
     * {@code ~/.minesweeper-qa-lab/statistics.json}.
     *
     * @return default statistics file path
     */
    public static Path defaultFile() {
        return Path.of(
                System.getProperty("user.home"),
                ".minesweeper-qa-lab",
                "statistics.json"
        );
    }

    /** Records a win for the specified difficulty level.
     *
     * @param difficulty difficulty level of the completed game
     * @param seconds time taken to complete the game, in seconds
     */
    @Override
    public void recordWin(Difficulty difficulty, int seconds) {
        stats.put(difficulty, get(difficulty).withWin(seconds));
        save();
    }

    /** Records a loss for the specified difficulty level.
     *
     * @param difficulty difficulty level of the lost game
     */
    @Override
    public void recordLoss(Difficulty difficulty) {
        stats.put(difficulty, get(difficulty).withLoss());
        save();
    }

    /** Returns statistics for the specified difficulty level.
     *
     * @param difficulty difficulty level to retrieve statistics for
     * @return statistics associated with the specified difficulty
     * @throws NullPointerException if the difficulty is null
     */
    @Override
    public DifficultyStats get(Difficulty difficulty) {
        Objects.requireNonNull(difficulty);

        return stats.getOrDefault(difficulty, DifficultyStats.EMPTY);
    }

    /** Resets all statistics and saves the empty state to the file.
     *
     * <p>Existing backups of corrupted files are not modified.
     *
     * {@inheritDoc}
     */
    @Override
    public void reset() {
        stats.clear();
        save();
    }

    /** Loads statistics from the JSON file.
     *
     * <p>If reading or parsing fails, the corrupted file is moved aside.
     * Unsupported format versions are preserved.
     */
    private void load() {

        if (!Files.exists(file)) {
            return;
        }

        try {
            JsonNode root = mapper.readTree(file.toFile());

            if (root == null || root.isMissingNode()) {
                return;
            }

            readRoot(root);

        } catch (UnsupportedStatsVersionException e) {
            unsupportedFormat = true;

            log.log(System.Logger.Level.WARNING,
                    "Unsupported statistics format in " + file
                            + ". Original file will be preserved.", e);

            stats.clear();

        } catch (IOException | IllegalArgumentException e) {
            log.log(System.Logger.Level.WARNING,
                    "Cannot read statistics from " + file
                            + ", starting with empty statistics", e);

            stats.clear();
            moveCorruptFileAside();
        }
    }


    /** Validates the root JSON object and reads statistics for each difficulty.
     *
     * <p>Invalid difficulty entries are skipped independently. Valid entries
     * remain available, and the original file is backed up if any entry
     * contains invalid data. After a successful backup the valid entries
     * are saved to the original file immediately.
     *
     * @param root root JSON node containing repository data
     */
    private void readRoot(JsonNode root) {

        if (!root.isObject()) {
            throw new IllegalArgumentException("Root must be an object");
        }

        JsonNode version = root.get("version");

        if (version == null || !version.isInt()) {
            throw new IllegalArgumentException(
                    "Field 'version' must be an integer"
            );
        }

        int actualVersion = version.asInt();

        if (actualVersion != FORMAT_VERSION) {
            throw new UnsupportedStatsVersionException(
                    "Unsupported format version: " + actualVersion
            );
        }

        JsonNode entries = root.path("stats");

        if (!entries.isObject()) {
            throw new IllegalArgumentException(
                    "Field 'stats' must be an object"
            );
        }

        boolean hasCorruptedEntries = false;

        for (Difficulty difficulty : Difficulty.values()) {
            JsonNode node = entries.path(difficulty.name());

            if (node.isMissingNode()) {
                continue;
            }

            if (!node.isObject()) {
                hasCorruptedEntries = true;

                log.log(
                        System.Logger.Level.WARNING,
                        "Skipping invalid statistics entry for "
                                + difficulty.name() + " in " + file
                );

                continue;
            }

            try {
                DifficultyStats entry = readEntry(node);
                stats.put(difficulty, entry);

            } catch (IllegalArgumentException e) {
                hasCorruptedEntries = true;

                log.log(
                        System.Logger.Level.WARNING,
                        "Skipping invalid statistics entry for "
                                + difficulty.name() + " in " + file,
                        e
                );
            }
        }

        // Write the valid entries back at once: without this they exist only
        // in memory and are lost if no result is recorded before the exit.
        if (hasCorruptedEntries && moveCorruptFileAside()) {
            save();
        }
    }

    /** Reads and validates statistics for a single difficulty level.
     *
     * @param node JSON object containing statistics
     * @return validated statistics entry
     */
    private static DifficultyStats readEntry(JsonNode node) {

        int wins = readInt(node, "wins");
        int losses = readInt(node, "losses");

        JsonNode best = node.path("bestTimeSeconds");

        OptionalInt bestTime = best.isMissingNode() || best.isNull()
                ? OptionalInt.empty()
                : OptionalInt.of(readInt(node, "bestTimeSeconds"));

        return new DifficultyStats(wins, losses, bestTime);
    }

    /** Reads an integer field from a JSON object.
     *
     * @param node JSON object containing the requested field
     * @param field name of the field to read
     * @return integer value of the field
     */
    private static int readInt(JsonNode node, String field) {

        JsonNode value = node.path(field);

        if (!value.isInt()) {
            throw new IllegalArgumentException(
                    "Field '" + field + "' must be an integer"
            );
        }

        return value.asInt();
    }

    /** Moves the corrupted statistics file to a backup location.
     *
     * <p>The backup file uses a timestamped {@code .corrupt} suffix.
     * Existing backups are never overwritten.
     * If the move fails, the error is logged.
     *
     * @return true if the file was moved
     */
    private boolean moveCorruptFileAside() {

        String timestamp = LocalDateTime.now()
                .format(BACKUP_TIMESTAMP);

        String baseName = file.getFileName() + ".corrupt." + timestamp;

        for (int suffix = 0; ; suffix++) {

            String backupName = suffix == 0
                    ? baseName
                    : baseName + "." + suffix;

            Path backup = file.resolveSibling(backupName);

            try {
                fileOperations.move(file, backup);
                return true;

            } catch (FileAlreadyExistsException e) {
                continue;
            } catch (IOException e) {
                log.log(System.Logger.Level.WARNING,
                        "Cannot move the damaged file aside: " + file, e);
                return false;
            }
        }
    }

    /** Serializes the current statistics and saves them to the JSON file.
     *
     * <p>Save failures are logged and do not propagate to the caller.
     */
    private void save() {

        if (unsupportedFormat) {
            log.log(System.Logger.Level.WARNING,
                    "Statistics were not saved because the existing file "
                            + "uses an unsupported format: " + file);
            return;
        }

        ObjectNode root = mapper.createObjectNode();
        root.put("version", FORMAT_VERSION);

        ObjectNode entries = root.putObject("stats");

        for (Difficulty difficulty : Difficulty.values()) {
            DifficultyStats entry = get(difficulty);

            ObjectNode node = entries.putObject(difficulty.name());
            node.put("wins", entry.wins());
            node.put("losses", entry.losses());

            if (entry.bestTimeSeconds().isPresent()) {
                node.put("bestTimeSeconds", entry.bestTimeSeconds().getAsInt());
            } else {
                node.putNull("bestTimeSeconds");
            }
        }

        try {
            write(root);
        } catch (IOException e) {
            log.log(System.Logger.Level.ERROR,
                    "Cannot save statistics to " + file, e);
        }
    }

    /** Writes JSON data to a temporary file and replaces the target file.
     *
     * <p>An atomic move is attempted first. If the filesystem does not
     * support atomic moves, a regular replacement is performed instead.
     * The temporary file is deleted regardless of the operation result.
     *
     * @param root JSON object to write
     * @throws IOException if directory creation, writing, moving,
     *                     or temporary file deletion fails
     */
    private void write(ObjectNode root) throws IOException {

        Files.createDirectories(directory);

        Path temp = Files.createTempFile(directory, "statistics", ".tmp");

        try {
            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(temp.toFile(), root);

            try {
                fileOperations.move(
                        temp, file, StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException e) {
                fileOperations.move(
                        temp, file, StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {
            Files.deleteIfExists(temp);
        }
    }
}


