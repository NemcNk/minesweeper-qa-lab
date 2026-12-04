package stats;

import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;

/** Default filesystem implementation using Java NIO.
 */
final class NioStatsFileOperations implements StatsFileOperations {

    /** Moves a file using the standard NIO API.
     *
     * @param source source file
     * @param target destination file
     * @param options move options
     * @throws IOException if the move fails
     */
    @Override
    public void move(Path source, Path target, CopyOption... options)
            throws IOException {
        Files.move(source, target, options);
    }
}
