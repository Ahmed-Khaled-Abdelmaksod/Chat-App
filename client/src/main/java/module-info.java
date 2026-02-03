module gov.iti.jets.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;
    requires java.rmi;
    requires gov.iti.jets.common;
    requires java.sql;
    requires java.desktop;
    requires javafx.swing;
    requires org.controlsfx.controls;
    requires javafx.media;
    // Open packages to JavaFX for FXML reflection
    opens gov.iti.jets to javafx.fxml;
    opens gov.iti.jets.controller to javafx.fxml;
    opens gov.iti.jets.controller.dialog to javafx.fxml;

    // Export packages
    exports gov.iti.jets;
    exports gov.iti.jets.controller;
    exports gov.iti.jets.controller.dialog;
    exports gov.iti.jets.controller.cell;
    exports gov.iti.jets.model;
    exports gov.iti.jets.util;
}
