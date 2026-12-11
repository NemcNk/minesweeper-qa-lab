package ui;

import javafx.geometry.Rectangle2D;

/** Source of the screen area that application windows may occupy.
 * Abstracts the display so that window sizing can be tested
 * with a fixed screen on any machine.
 * <p>The interface belongs to the UI layer (its consumer). The JavaFX
 * implementation is {@link FxScreenArea}, a test double is a lambda.
 */
@FunctionalInterface
public interface ScreenArea {

    /** Returns the usable screen area, excluding system bars.
     *
     * @return the visible bounds of the screen.
     */
    Rectangle2D visibleBounds();
}
