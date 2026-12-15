module org.example.et_mvc {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.kordamp.bootstrapfx.core;
    requires mysql.connector.j;
    requires jdk.jdi;
    requires java.desktop;

    opens org.example.et_mvc to javafx.fxml;
    exports org.example.et_mvc;
    exports org.example.et_mvc.controller;
    opens org.example.et_mvc.controller to javafx.fxml;
}