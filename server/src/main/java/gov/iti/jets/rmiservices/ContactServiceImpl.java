package gov.iti.jets.rmiservices;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dao.ContactDao;
import gov.iti.jets.dao.ContactDaoImpl;
import gov.iti.jets.dao.UserDao;
import gov.iti.jets.dao.UserDaoImpl;
import gov.iti.jets.dto.ContactDto;
import gov.iti.jets.entity.Contact;
import gov.iti.jets.entity.User;
import gov.iti.jets.interfaces.contact.ContactServiceInt;

import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ContactServiceImpl extends UnicastRemoteObject implements ContactServiceInt {

    private ContactDao contactDao;
    private UserDao userDao;


    public ContactServiceImpl() throws RemoteException{
        contactDao = ContactDaoImpl.getInstance();
        userDao = UserDaoImpl.getInstance();
    }

    @Override
    public List<ContactDto> getAllContacts(long ownerId) throws RemoteException, SQLException {
        List<Contact> contacts = contactDao.findAllContacts(ownerId);

       // for(Contact c: contacts) System.out.println(c);
        List<ContactDto> contactDtos = new ArrayList<>();
        try {
            for (Contact c : contacts) {
                Optional<User> user = userDao.findById(c.getContactId());
                if (user.isPresent()) {
                    ContactDto contactDto = new ContactDto();
                    contactDto.setContactId(user.get().getId());
                    contactDto.setDisplayName(user.get().getFirstName());

                    String url = user.get().getPictureUrl();
                    byte[] pic = FileUtil.loadFile(url);
                    contactDto.setPicture(pic);

                    contactDto.setEmail(user.get().getEmail());
                    contactDto.setPhone(user.get().getPhoneNumber());
                    contactDto.setCategory(c.getCategory());
                    contactDto.setAddedAt(Timestamp.valueOf(LocalDateTime.now()));
                    contactDtos.add(contactDto);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return  contactDtos;
    }
//    @Override
//    public boolean addContact(String ownerPhone, String contactPhone) throws RemoteException {
//        return false;
//    }

    @Override
    public boolean blockContact(String ownerPhone, String contactPhone) throws RemoteException {
        return false;
    }

    @Override
    public boolean unblockContact(String ownerPhone, String contactPhone) throws RemoteException {
        return false;
    }

    @Override
    public void ping() throws RemoteException {

    }
}
