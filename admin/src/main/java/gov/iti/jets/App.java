package gov.iti.jets;

import gov.iti.jets.enums.Gender;
import gov.iti.jets.interfaces.admin.AdminServiceInt;
import gov.iti.jets.rmiservices.AdminServiceGetter;

import java.rmi.RemoteException;
import java.util.Map;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args ) {

        System.out.println( "Hello World!" );
        AdminServiceInt adminService = AdminServiceGetter.getAdminService();
        try {
            System.out.println("Users Count : " + adminService.getAllUsersCount());
            System.out.println("Groups Count : " + adminService.getAllGroupsCount());
//            adminService.stopServer();
//            Thread.sleep(1000);
//            adminService.startServer();
//            System.out.println("start service :)");
//            Thread.sleep(1000);
//            adminService.stopServer();
//            System.out.println("stop service :)");
            Map<Gender,Long> genderStats = adminService.getGenderStats();
            genderStats.forEach(
                    (gender, count) -> {
                        System.out.println(gender + " : " + count);
                    }
            );
            Map<String,Long> countryData= adminService.getCountriesStats();
            countryData.forEach(
                    (country, count) -> {
                        System.out.println(country + " : " + count);
                    }
            );
            System.out.println();
            System.out.println("online users : " + adminService.getAllOnlineUsersCount());
        } catch (RemoteException e) {
            System.out.println("Error in service");
        }
//        catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
    }
}
