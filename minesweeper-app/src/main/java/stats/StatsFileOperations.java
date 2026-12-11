package stats;

import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.Path;

/** Abstraction for filesystem move operations.
 *
 * <p>Allows filesystem failures to be simulated in tests.
 */
public interface StatsFileOperations {

    /** Moves a file to the specified destination.
     *
     * @param source source file
     * @param target destination file
     * @param options move options
     * @throws IOException if the move fails
     */
    void move(Path source, Path target, CopyOption... options)
            throws IOException;
}
