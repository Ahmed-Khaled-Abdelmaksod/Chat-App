package gov.iti.jets;

import gov.iti.jets.dto.AdminDto;
import gov.iti.jets.dto.AdminLoginResultDto;
import gov.iti.jets.dto.LoginDto;
import gov.iti.jets.enums.AdminRole;
import gov.iti.jets.enums.AdminStatus;
import gov.iti.jets.enums.Gender;
import gov.iti.jets.interfaces.admin.AdminAuthServiceInt;
import gov.iti.jets.rmiservices.AdminAuthServiceGetter;
import gov.iti.jets.ui.helpers.ServerStageCoordinator;
import javafx.application.Application;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("JConnect Admin");

        ServerStageCoordinator coordinator = ServerStageCoordinator.getInstance();
        coordinator.init(primaryStage);

        primaryStage.setMaximized(true);
        primaryStage.setMinWidth(1280);
        primaryStage.setMinHeight(800);
        coordinator.switchToLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
