package model;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for {@link CellSnapshot}.
 *
 * <p>Verifies constructor validation, snapshot equality,
 * hash code consistency and support for all cell content
 * and state combinations.
 */
@Epic("Game")
@Feature("Game Model")
@Severity(SeverityLevel.NORMAL)
@Tag("Unit")
class CellSnapshotTest {

    /** Verifies that creating a snapshot with null content
     * throws IllegalArgumentException.
     */
    @Test
    @Story("Snapshot validation")
    @Description(
            "Verifies that the CellSnapshot constructor rejects "
                    + "null content with IllegalArgumentException."
    )
    void shouldThrowExceptionWhenContentIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CellSnapshot(null, CellState.CLOSED)
        );
    }

    /** Verifies that creating a snapshot with null state
     * throws IllegalArgumentException.
     */
    @Test
    @Story("Snapshot validation")
    @Description(
            "Verifies that the CellSnapshot constructor rejects "
                    + "null state with IllegalArgumentException."
    )
    void shouldThrowExceptionWhenStateIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new CellSnapshot(CellContent.ZERO, null)
        );
    }

    /** Verifies that a snapshot is correctly created
     * when both constructor arguments are valid.
     */
    @Test
    @Story("Snapshot creation")
    @Description(
            "Verifies that a snapshot stores and returns "
                    + "the specified content and cell state."
    )
    void shouldCreateSnapshotWhenAllArgumentsAreValid() {
        CellSnapshot snapshot = new CellSnapshot(
                CellContent.NUM3,
                CellState.CLOSED
        );

        assertEquals(CellContent.NUM3, snapshot.getContent());
        assertEquals(CellState.CLOSED, snapshot.getState());
    }

    /** Verifies that a snapshot is equal to itself.
     */
    @Test
    @Story("Snapshot equality")
    @Description(
            "Verifies the reflexive property of equals(): "
                    + "a snapshot must be equal to itself."
    )
    void shouldReturnTrueWhenComparingObjectWithItself() {
        CellSnapshot snapshot = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        assertEquals(snapshot, snapshot);
    }

    /** Verifies that a snapshot is not equal to null.
     */
    @Test
    @Story("Snapshot equality")
    @Description(
            "Verifies that equals() returns false when "
                    + "the snapshot is compared with null."
    )
    void shouldReturnFalseWhenComparingWithNull() {
        CellSnapshot snapshot = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        assertNotEquals(null, snapshot);
    }

    /** Verifies that a snapshot is not equal to an object
     * of a different class.
     */
    @Test
    @Story("Snapshot equality")
    @Description(
            "Verifies that equals() returns false when "
                    + "the snapshot is compared with an object "
                    + "of a different class."
    )
    void shouldReturnFalseWhenComparingWithDifferentClass() {
        CellSnapshot snapshot = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        assertNotEquals(snapshot, "not a snapshot");
    }

    /** Verifies that snapshots with identical content
     * and state are equal.
     */
    @Test
    @Story("Snapshot equality")
    @Description(
            "Verifies that two snapshots containing identical "
                    + "content and cell state are considered equal."
    )
    void shouldReturnTrueWhenContentAndStateAreEqual() {
        CellSnapshot first = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        CellSnapshot second = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        assertEquals(first, second);
    }

    /** Verifies that snapshots with different content
     * are not equal.
     */
    @Test
    @Story("Snapshot equality")
    @Description(
            "Verifies that snapshots with different cell content "
                    + "are considered unequal even when their "
                    + "cell states are identical."
    )
    void shouldReturnFalseWhenContentIsDifferent() {
        CellSnapshot first = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        CellSnapshot second = new CellSnapshot(
                CellContent.NUM2,
                CellState.CLOSED
        );

        assertNotEquals(first, second);
    }

    /** Verifies that snapshots with different states
     * are not equal.
     */
    @Test
    @Story("Snapshot equality")
    @Description(
            "Verifies that snapshots with different cell states "
                    + "are considered unequal even when their "
                    + "content is identical."
    )
    void shouldReturnFalseWhenStateIsDifferent() {
        CellSnapshot first = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        CellSnapshot second = new CellSnapshot(
                CellContent.NUM1,
                CellState.OPENED
        );

        assertNotEquals(first, second);
    }

    /** Verifies that equal snapshots have identical hash codes.
     */
    @Test
    @Story("Snapshot hash code")
    @Description(
            "Verifies the equals-hashCode contract: "
                    + "equal snapshots must return the same hash code."
    )
    void shouldReturnSameHashCodeForEqualSnapshots() {
        CellSnapshot first = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        CellSnapshot second = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        assertEquals(first.hashCode(), second.hashCode());
    }

    /** Verifies that repeated hash code calls return
     * the same value for an unchanged snapshot.
     */
    @Test
    @Story("Snapshot hash code")
    @Description(
            "Verifies that hashCode() returns a consistent value "
                    + "across multiple calls on the same unchanged snapshot."
    )
    void shouldReturnConsistentHashCode() {
        CellSnapshot snapshot = new CellSnapshot(
                CellContent.NUM1,
                CellState.CLOSED
        );

        int firstHash = snapshot.hashCode();
        int secondHash = snapshot.hashCode();

        assertEquals(firstHash, secondHash);
    }

    /** Verifies that snapshots can be created with every
     * available cell state.
     *
     * @param state cell state to test
     */
    @ParameterizedTest
    @EnumSource(CellState.class)
    @Story("Snapshot state support")
    @Description(
            "Verifies that CellSnapshot correctly stores "
                    + "every available CellState enum value."
    )
    void shouldCreateSnapshotWithEveryCellState(CellState state) {

        CellSnapshot snapshot = new CellSnapshot(
                CellContent.ZERO,
                state
        );

        assertThat(snapshot.getState()).isEqualTo(state);
    }

    /** Verifies that snapshots can be created with every
     * available cell content.
     *
     * @param content cell content to test
     */
    @ParameterizedTest
    @EnumSource(CellContent.class)
    @Story("Snapshot content support")
    @Description(
            "Verifies that CellSnapshot correctly stores "
                    + "every available CellContent enum value."
    )
    void shouldCreateSnapshotWithEveryCellContent(CellContent content) {

        CellSnapshot snapshot = new CellSnapshot(
                content,
                CellState.CLOSED
        );

        assertThat(snapshot.getContent()).isEqualTo(content);
    }

    /** Verifies that every combination of cell content
     * and cell state can be used to create a snapshot.
     */
    @Test
    @Story("Snapshot combinations")
    @Description(
            "Verifies that CellSnapshot correctly stores "
                    + "all possible combinations of CellContent "
                    + "and CellState enum values."
    )
    void shouldSupportEveryContentAndStateCombination() {

        for (CellContent content : CellContent.values()) {
            for (CellState state : CellState.values()) {

                CellSnapshot snapshot =
                        new CellSnapshot(content, state);

                assertThat(snapshot.getContent()).isEqualTo(content);
                assertThat(snapshot.getState()).isEqualTo(state);
            }
        }
    }
}

