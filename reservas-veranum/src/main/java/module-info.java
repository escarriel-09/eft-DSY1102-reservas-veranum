module cl.veranum {
    requires javafx.controls;
    requires javafx.fxml;

    opens cl.veranum to javafx.fxml;
    exports cl.veranum;
}
