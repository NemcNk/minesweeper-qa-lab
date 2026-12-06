module minesweeper {

    requires javafx.controls;
    requires java.desktop;
    requires java.management;
    requires com.fasterxml.jackson.databind;

    opens images;
    opens styles;
    opens core;

    exports app;
    exports ui;
}
