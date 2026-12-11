package ui;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

/** An implementation of {@link ScreenArea} backed by the JavaFX primary
 * screen.
 */
public final class FxScreenArea implements ScreenArea {

    /** Returns the visual bounds of the primary screen.
     *
     * @return the usable area of the primary screen.
     */
    @Override
    public Rectangle2D visibleBounds() {
        return Screen.getPrimary().getVisualBounds();
    }
}
