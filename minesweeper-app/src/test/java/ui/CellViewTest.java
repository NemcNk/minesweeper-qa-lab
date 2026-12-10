package ui;

import io.qameta.allure.*;
import javafx.scene.Node;
import javafx.scene.control.Label;
import model.CellContent;
import model.CellSnapshot;
import model.CellState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** UI tests for {@link CellView}.
 */
@Epic("Game")
@Feature("Cell View")
@Severity(SeverityLevel.CRITICAL)
@Tag("UI")
class CellViewTest {

    @Test
    @DisplayName("Should display wrong flag")
    @Story("Cell rendering")
    void displaysWrongFlag() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.ZERO,
                CellState.WRONG_FLAG
        ));

        assertThat(view.getStyleClass())
                .contains("opened");

        assertThat(view.getChildren())
                .hasSize(1);

        assertThat(view.getChildren().get(0))
                .isInstanceOf(Label.class);

        Label label = (Label) view.getChildren().get(0);

        assertThat(label.getText())
                .isEqualTo("✕");

        assertThat(label.getStyleClass())
                .contains(
                        "cell-glyph",
                        "cell-wrong-flag",
                        "cell-glyph-large"
                );
    }

    @Test
    @DisplayName("Should reject null cell snapshot")
    @Story("Cell validation")
    void rejectsNullCell() {

        CellView view = new CellView(40);

        assertThatThrownBy(() -> view.setCell(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Cell cannot be null");
    }

    @Test
    @DisplayName("Should return current cell snapshot")
    @Story("Cell state")
    void returnsCurrentCell() {

        CellView view = new CellView(40);

        CellSnapshot snapshot = new CellSnapshot(
                CellContent.ZERO,
                CellState.OPENED
        );

        view.setCell(snapshot);

        assertThat(view.getCurrentCell())
                .isSameAs(snapshot);
    }

    @Test
    @DisplayName("Should use small glyph for small cells")
    @Story("Glyph sizing")
    void usesSmallGlyph() {

        CellView view = new CellView(20);

        view.setCell(new CellSnapshot(
                CellContent.ZERO,
                CellState.WRONG_FLAG
        ));

        assertThat(view.getChildren().get(0).getStyleClass())
                .contains("cell-glyph-small");
    }

    @Test
    @DisplayName("Should use medium glyph for medium cells")
    @Story("Glyph sizing")
    void usesMediumGlyph() {

        CellView view = new CellView(25);

        view.setCell(new CellSnapshot(
                CellContent.ZERO,
                CellState.WRONG_FLAG
        ));

        assertThat(view.getChildren().get(0).getStyleClass())
                .contains("cell-glyph-medium");
    }

    @Test
    @DisplayName("Should use large glyph for large cells")
    @Story("Glyph sizing")
    void usesLargeGlyph() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.ZERO,
                CellState.WRONG_FLAG
        ));

        assertThat(view.getChildren().get(0).getStyleClass())
                .contains("cell-glyph-large");
    }

    @Test
    @DisplayName("Should display opened cell with number")
    @Story("Cell rendering")
    void displaysOpenedNumber() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.NUM1,
                CellState.OPENED
        ));

        assertThat(view.getChildren())
                .hasSize(1);

        Node node = view.getChildren().get(0);

        assertThat(node)
                .isInstanceOf(Label.class);

        Label label = (Label) node;

        assertThat(label.getText())
                .isEqualTo("1");

        assertThat(label.getStyleClass())
                .contains("number-1", "cell-glyph-large");
    }

    @Test
    @DisplayName("Should remove previous number styles")
    @Story("Cell rendering")
    void removesPreviousNumberStyles() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.NUM1,
                CellState.OPENED
        ));

        Label label = (Label) view.getChildren().get(0);

        label.getStyleClass().add("cell-number-old");

        view.setCell(new CellSnapshot(
                CellContent.NUM2,
                CellState.OPENED
        ));

        label = (Label) view.getChildren().get(0);

        assertThat(label.getText())
                .isEqualTo("2");

        assertThat(label.getStyleClass())
                .contains("number-2")
                .doesNotContain("number-1", "cell-number-old");
    }

    @Test
    @DisplayName("Should display all numbered cell contents")
    @Story("Cell rendering")
    void displaysAllNumberedContents() {

        CellContent[] contents = {
                CellContent.NUM1,
                CellContent.NUM2,
                CellContent.NUM3,
                CellContent.NUM4,
                CellContent.NUM5,
                CellContent.NUM6,
                CellContent.NUM7,
                CellContent.NUM8
        };

        CellView view = new CellView(40);

        for (CellContent content : contents) {

            view.setCell(new CellSnapshot(
                    content,
                    CellState.OPENED
            ));

            Label label = (Label) view.getChildren().get(0);

            assertThat(label.getText())
                    .isEqualTo(String.valueOf(content.getNumber()));

            assertThat(label.getStyleClass())
                    .contains("number-" + content.getNumber());
        }
    }

    @Test
    @DisplayName("Should display empty opened cell without children")
    @Story("Cell rendering")
    void displaysEmptyOpenedCell() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.ZERO,
                CellState.OPENED
        ));

        assertThat(view.getStyleClass())
                .contains("opened");

        assertThat(view.getChildren())
                .isEmpty();
    }

    @Test
    @DisplayName("Should display closed cell")
    @Story("Cell rendering")
    void displaysClosedCell() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.ZERO,
                CellState.CLOSED
        ));

        assertThat(view.getStyleClass())
                .contains("closed");

        assertThat(view.getChildren())
                .isEmpty();
    }

    @Test
    @DisplayName("Should display flagged cell")
    @Story("Cell rendering")
    void displaysFlaggedCell() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.ZERO,
                CellState.FLAGGED
        ));

        assertThat(view.getStyleClass())
                .contains("closed");

        assertThat(view.getChildren())
                .hasSize(1);

        Label label = (Label) view.getChildren().get(0);

        assertThat(label.getText())
                .isEqualTo("⚑");

        assertThat(label.getStyleClass())
                .contains("cell-flag");
    }

    @Test
    @DisplayName("Should display exploded mine")
    @Story("Cell rendering")
    void displaysExplodedMine() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.BOMB,
                CellState.EXPLODED
        ));

        assertThat(view.getStyleClass())
                .contains("opened", "bombed");

        assertThat(view.getChildren())
                .hasSize(1);

        assertThat(view.getChildren().get(0))
                .isInstanceOf(MineIcon.class);
    }

    @Test
    @DisplayName("Should display opened mine")
    @Story("Cell rendering")
    void displaysOpenedMine() {

        CellView view = new CellView(40);

        view.setCell(new CellSnapshot(
                CellContent.BOMB,
                CellState.OPENED
        ));

        assertThat(view.getStyleClass())
                .contains("opened");

        assertThat(view.getChildren())
                .hasSize(1);

        assertThat(view.getChildren().get(0))
                .isInstanceOf(MineIcon.class);
    }

    @Test
    @DisplayName("Should initialize with closed empty cell")
    @Story("Cell initialization")
    void initializesClosedCell() {

        CellView view = new CellView(40);

        assertThat(view.getCurrentCell().getState())
                .isEqualTo(CellState.CLOSED);

        assertThat(view.getCurrentCell().getContent())
                .isEqualTo(CellContent.ZERO);

        assertThat(view.getStyleClass())
                .contains("closed");
    }

    @Test
    @DisplayName("Should update cell snapshot repeatedly")
    @Story("Cell state")
    void updatesCellRepeatedly() {

        CellView view = new CellView(40);

        CellSnapshot first = new CellSnapshot(
                CellContent.NUM1,
                CellState.OPENED
        );

        CellSnapshot second = new CellSnapshot(
                CellContent.ZERO,
                CellState.CLOSED
        );

        view.setCell(first);
        view.setCell(second);

        assertThat(view.getCurrentCell())
                .isSameAs(second);

        assertThat(view.getStyleClass())
                .contains("closed")
                .doesNotContain("opened", "bombed");

        assertThat(view.getChildren())
                .isEmpty();
    }
}