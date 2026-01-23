module gov.iti.jets.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires gov.iti.jets.common;
    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome5;

    // Open packages to JavaFX for FXML reflection
    opens gov.iti.jets to javafx.fxml;
    opens gov.iti.jets.controller to javafx.fxml;
    opens gov.iti.jets.controller.dialog to javafx.fxml;

    // Export packages
    exports gov.iti.jets;
    exports gov.iti.jets.controller;
    exports gov.iti.jets.controller.dialog;
    exports gov.iti.jets.model;
    exports gov.iti.jets.service;
    exports gov.iti.jets.util;
    exports gov.iti.jets.network;
}
