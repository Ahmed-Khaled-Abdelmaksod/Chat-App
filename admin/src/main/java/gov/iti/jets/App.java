package gov.iti.jets;

import gov.iti.jets.interfaces.admin.AdminServiceInt;
import gov.iti.jets.rmiservices.AdminServiceGetter;

import java.rmi.RemoteException;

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
            System.out.println("Count : " + adminService.getAllUsersCount());
        } catch (RemoteException e) {
            System.out.println("Error in service");
        }
    }
}
