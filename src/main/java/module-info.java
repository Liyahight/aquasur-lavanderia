module org.example.et_mvc {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    requires org.kordamp.bootstrapfx.core;
    requires mysql.connector.j;

    opens org.example.et_mvc to javafx.fxml;
    exports org.example.et_mvc;
    exports org.example.et_mvc.controller;
    opens org.example.et_mvc.controller to javafx.fxml;
    opens org.example.et_mvc.model to javafx.base;
}