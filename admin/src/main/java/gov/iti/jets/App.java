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
        AdminAuthServiceInt adminAuthService = AdminAuthServiceGetter.getAdminAuthService();
        AdminDto adminDto = new AdminDto(1L,"01112872038","Ahmed","Khaled","aaaa@email.com",null, Gender.MALE,"Egypt", LocalDate.now(), AdminStatus.PENDING, LocalDateTime.now(), AdminRole.SUPERADMIN);
        try {
            adminAuthService.register(adminDto);
//            AdminLoginResultDto adminLoginResultDto = adminAuthService.login(new LoginDto("01112872037","ahmed123"));
//            System.out.println("Admin login status : " + adminLoginResultDto.getLoginStatus());
//            System.out.println("is first login : " + adminLoginResultDto.isFirstLogin());
//            System.out.println("Updating password to ahmed123");
//            boolean st = adminAuthService.updatePassword(adminLoginResultDto.getAdminDto(),"ahmed123");
//            if(st) {
//                System.out.println("pass changed to ahmed123");
//            }else {
//                System.out.println("pass not changed");
//            }
            //throw new RemoteException();
        }catch (RemoteException e) {
            System.err.println("Server Connection Error");
        }
        coordinator.switchToLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
