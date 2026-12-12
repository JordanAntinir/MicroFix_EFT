module cl.duoc.microfix.microfix_eft {
    requires javafx.controls;
    requires javafx.fxml;

    opens cl.duoc.microfix.microfix_eft to javafx.fxml;
    opens cl.duoc.microfix.microfix_eft.controller to javafx.fxml;
    opens cl.duoc.microfix.microfix_eft.model to javafx.base, javafx.fxml;
    exports cl.duoc.microfix.microfix_eft;
}