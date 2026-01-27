module gov.iti.jets.common {
    requires java.rmi;
    requires java.sql;
    exports gov.iti.jets.interfaces;
    exports gov.iti.jets.dto;
    exports gov.iti.jets.helpers;
    exports gov.iti.jets.enums;
    exports gov.iti.jets.interfaces.clientcallbacks;
}