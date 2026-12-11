package core;

import model.Coord;
import model.GameConfig;

import java.util.HashSet;
import java.util.Set;

/** Test utility for creating games with predefined bomb layouts.
 *
 * <p>Builds game instances from ASCII maps, allowing tests
 * to define board dimensions and bomb positions explicitly.
 *
 * <p>This class is part of test infrastructure and does not
 * represent independent test scenarios.
 */
final class TestBoards {

    private TestBoards() {
    }

    /** Builds a game with a fixed bomb layout.
     *
     * <p>The {@code '*'} character represents a bomb.
     * Any other character represents an empty cell.
     * The layout ignores the safe area, so the test
     * must choose a suitable first click itself.
     *
     * @param rows ASCII representation of the board
     * @return game initialized with the specified bomb layout
     */
    static Game game(String... rows) {
        return game(GameEventListener.NONE, rows);
    }

    /** Builds a game with a fixed bomb layout and a custom
     * event listener.
     *
     * <p>The {@code '*'} character represents a bomb.
     * Any other character represents an empty cell.
     * The layout ignores the safe area, so the test
     * must choose a suitable first click itself.
     *
     * @param listener listener that receives game events
     * @param rows ASCII representation of the board
     * @return game initialized with the specified bomb layout
     *         and event listener
     */
    static Game game(GameEventListener listener, String... rows) {

        int height = rows.length;
        int width = rows[0].length();

        Set<Coord> bombs = new HashSet<>();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (rows[y].charAt(x) == '*') {
                    bombs.add(new Coord(x, y));
                }
            }
        }

        GameConfig config = new GameConfig(width, height, bombs.size());

        return new Game(config, (geometry, count, safe) -> bombs, listener);
    }

    /** Creates a coordinate for the specified column and row.
     *
     * @param x column coordinate
     * @param y row coordinate
     * @return coordinate with the specified position
     */
    static Coord at(int x, int y) {
        return new Coord(x, y);
    }
}
