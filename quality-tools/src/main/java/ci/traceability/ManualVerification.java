package ci.traceability;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Requirements that are verified manually and therefore have no
 * automated test.
 *
 * <p>The file is a JSON object that maps a requirement ID to the
 * explanation of how the requirement is verified, for example
 * {@code {"REQ-060": "Response time is measured before a release"}}.</p>
 */
public final class ManualVerification {

    /** Shared JSON reader. */
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * Prevents instantiation of this utility class.
     */
    private ManualVerification() {
        throw new IllegalStateException(
                "Utility class must not be instantiated"
        );
    }

    /**
     * Reads the file with manually verified requirements.
     *
     * @param file JSON file; a {@code null} or missing file means none
     * @return requirement ID to explanation, empty if there is no file
     * @throws IOException if the file exists but cannot be read
     */
    public static Map<String, String> load(final Path file)
            throws IOException {
        if (file == null || !Files.isRegularFile(file)) {
            return Map.of();
        }
        final Map<String, String> loaded = MAPPER.readValue(
                file.toFile(),
                new TypeReference<LinkedHashMap<String, String>>() { }
        );
        return Map.copyOf(loaded);
    }
}
