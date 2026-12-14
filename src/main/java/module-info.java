module cl.duoc.microfix.microfix_eft {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.microfix.microfix_eft to javafx.fxml;
    opens cl.duoc.microfix.microfix_eft.controller to javafx.fxml;
    opens cl.duoc.microfix.microfix_eft.model to javafx.base, javafx.fxml;
    opens cl.duoc.microfix.microfix_eft.view to javafx.fxml;

    exports cl.duoc.microfix.microfix_eft;
    exports cl.duoc.microfix.microfix_eft.conexion;
}