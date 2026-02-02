module admin {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.rmi;
    requires gov.iti.jets.common;
    requires javafx.base;
    requires jdk.jdi;
    opens gov.iti.jets to javafx.fxml;
    opens gov.iti.jets.ui.controllers to javafx.fxml;



    exports gov.iti.jets;
    exports gov.iti.jets.ui.controllers;
    exports gov.iti.jets.ui.helpers;
    exports gov.iti.jets.rmiservices;
}