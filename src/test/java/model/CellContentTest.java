package model;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for {@link CellContent}.
 *
 * <p>Verifies numeric content progression and exception handling
 * for content types that cannot be incremented.
 */
@Epic("Game")
@Feature("Game Model")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class CellContentTest {

    /** Verifies that every numeric content returns the next
     * consecutive numeric content.
     */
    @Test
    @Story("Numeric content progression")
    @DisplayName("Should return the next number for every numeric content")
    @Description(
            "Verifies that getNextNumber() returns the next numeric "
                    + "CellContent value for every number from ZERO to NUM7."
    )
    void shouldReturnNextNumberForEveryNumericContent() {
        assertEquals(CellContent.NUM1, CellContent.ZERO.getNextNumber());
        assertEquals(CellContent.NUM2, CellContent.NUM1.getNextNumber());
        assertEquals(CellContent.NUM3, CellContent.NUM2.getNextNumber());
        assertEquals(CellContent.NUM4, CellContent.NUM3.getNextNumber());
        assertEquals(CellContent.NUM5, CellContent.NUM4.getNextNumber());
        assertEquals(CellContent.NUM6, CellContent.NUM5.getNextNumber());
        assertEquals(CellContent.NUM7, CellContent.NUM6.getNextNumber());
        assertEquals(CellContent.NUM8, CellContent.NUM7.getNextNumber());
    }

    /** Verifies that requesting the next number after NUM8
     * throws IllegalStateException.
     */
    @Test
    @Story("Numeric content validation")
    @DisplayName("Should throw an exception when current content is NUM8")
    @Description(
            "Verifies that getNextNumber() throws IllegalStateException "
                    + "when the current content is NUM8, because no "
                    + "higher numeric content exists."
    )
    void shouldThrowExceptionWhenCurrentContentIsNum8() {
        assertThrows(
                IllegalStateException.class,
                () -> CellContent.NUM8.getNextNumber()
        );
    }

    /** Verifies that requesting the next number for a bomb
     * throws IllegalStateException.
     */
    @Test
    @Story("Non-numeric content validation")
    @DisplayName("Should throw an exception when current content is BOMB")
    @Description(
            "Verifies that getNextNumber() throws IllegalStateException "
                    + "when the current content is BOMB, because bomb "
                    + "content cannot be incremented."
    )
    void shouldThrowExceptionWhenCurrentContentIsBomb() {
        assertThrows(
                IllegalStateException.class,
                () -> CellContent.BOMB.getNextNumber()
        );
    }
}
