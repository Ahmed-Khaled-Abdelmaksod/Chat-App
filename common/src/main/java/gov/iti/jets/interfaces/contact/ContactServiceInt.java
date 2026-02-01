package gov.iti.jets.interfaces.contact;

import gov.iti.jets.dto.ContactDto;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.sql.SQLException;
import java.util.List;

public interface ContactServiceInt extends Remote{
    List<ContactDto> getAllContacts(long ownerId) throws RemoteException, SQLException;
    //boolean addContact(String ownerPhone, String contactPhone) throws RemoteException;


    boolean blockContact(String ownerPhone, String contactPhone) throws RemoteException;
    boolean unblockContact(String ownerPhone, String contactPhone) throws RemoteException;

    void ping() throws RemoteException;
}
