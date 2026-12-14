module cl.veranum {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.veranum to javafx.fxml;
    exports cl.veranum;
}
