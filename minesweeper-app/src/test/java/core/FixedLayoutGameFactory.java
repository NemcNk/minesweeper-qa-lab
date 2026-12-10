package core;

import model.Difficulty;
import session.GameFactory;

/** Test implementation of {@link GameFactory} that creates games
 * using the same predefined ASCII board layout.
 *
 * <p>The {@code '*'} character represents a bomb.
 *
 * <p>This class belongs to the {@code core} package because the
 * constructor accepting a predefined bomb layout has package-private
 * visibility. This avoids exposing additional methods in the
 * production API solely for testing purposes.
 */
public final class FixedLayoutGameFactory implements GameFactory {

    private final String[] rows;

    /** Creates a factory using the specified board layout.
     *
     * @param rows board rows defining the game layout,
     *             see {@link TestBoards#game(String...)}
     */
    public FixedLayoutGameFactory(String... rows) {
        this.rows = rows.clone();
    }

    /** Creates a game using the predefined board layout.
     *
     * @param difficulty game difficulty
     * @return game initialized from the predefined layout.
     * */
    @Override
    public Game create(Difficulty difficulty) {
        return TestBoards.game(rows);
    }
}
