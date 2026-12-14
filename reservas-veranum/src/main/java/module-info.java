module cl.veranum {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.veranum to javafx.fxml;
    opens cl.veranum.controller to javafx.fxml;
    opens cl.veranum.model to javafx.base;

    exports cl.veranum;
    exports cl.veranum.controller;
}