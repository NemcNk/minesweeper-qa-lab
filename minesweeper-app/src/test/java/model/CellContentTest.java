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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
        assertThat(CellContent.ZERO.getNextNumber())
                .isEqualTo(CellContent.NUM1);
        assertThat(CellContent.NUM1.getNextNumber())
                .isEqualTo(CellContent.NUM2);
        assertThat(CellContent.NUM2.getNextNumber())
                .isEqualTo(CellContent.NUM3);
        assertThat(CellContent.NUM3.getNextNumber())
                .isEqualTo(CellContent.NUM4);
        assertThat(CellContent.NUM4.getNextNumber())
                .isEqualTo(CellContent.NUM5);
        assertThat(CellContent.NUM5.getNextNumber())
                .isEqualTo(CellContent.NUM6);
        assertThat(CellContent.NUM6.getNextNumber())
                .isEqualTo(CellContent.NUM7);
        assertThat(CellContent.NUM7.getNextNumber())
                .isEqualTo(CellContent.NUM8);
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
        assertThatThrownBy(CellContent.NUM8::getNextNumber)
                .isInstanceOf(IllegalStateException.class);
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
        assertThatThrownBy(CellContent.BOMB::getNextNumber)
                .isInstanceOf(IllegalStateException.class);
    }
}

