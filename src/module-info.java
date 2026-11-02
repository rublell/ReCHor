module ReCHor {
    requires javafx.controls;
    requires java.desktop;
    requires java.net.http;
    requires java.xml.crypto;

    exports rechor;
    exports rechor.timetable;
    exports rechor.gui;
    exports rechor.journey;
    exports rechor.timetable.mapped;
}