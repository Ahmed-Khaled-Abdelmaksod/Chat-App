module gov.iti.jets.common {
    requires java.rmi;
    requires java.sql;

    exports gov.iti.jets.helpers;
    exports gov.iti.jets.interfaces.Authentication;
    exports gov.iti.jets.dto;
    exports gov.iti.jets.exceptions;
    exports gov.iti.jets.interfaces.admin;
    exports gov.iti.jets.enums;
    opens gov.iti.jets.interfaces;
    exports gov.iti.jets.interfaces;
    exports gov.iti.jets.interfaces.clientcallbacks;
    exports gov.iti.jets.interfaces.contact;
    exports gov.iti.jets.commonutil;
    exports gov.iti.jets.interfaces.User;
}