package gov.iti.jets.service;


import gov.iti.jets.dao.ContactChatDao;
import gov.iti.jets.dao.ContactChatDaoImpl;
import gov.iti.jets.entity.ContactChat;
import gov.iti.jets.exception.ContactChatNotFoundException;

import javax.swing.text.html.Option;
import java.sql.SQLException;
import java.util.Optional;

public class ContactChatService {
    private static final ContactChatService instance;

    static{
        instance = new ContactChatService(ContactChatDaoImpl.getInstance());
    }
    public static ContactChatService getInstance(){
        return instance;
    }

    private final ContactChatDao contactChatDao;

    public ContactChatService(ContactChatDao contactChatDao){
        this.contactChatDao = contactChatDao;
    }

    public ContactChat findById(long chatId) {
        try{
            Optional<ContactChat> contactChat = contactChatDao.findById(chatId);
            if(contactChat.isPresent())
                return contactChat.get();
            else{
                throw new ContactChatNotFoundException("Contact Chat with Chat Id " + chatId + "is not found");
            }
        }
        catch(SQLException e){

        }
        return null;
    }

    public ContactChat findByParticipant(long userId) {
        try{
           Optional<ContactChat> contactChat = contactChatDao.findByParticipant(userId);
           if(contactChat.isPresent())
               return contactChat.get();
           else{
               throw new ContactChatNotFoundException("Contact Chat with Participant Id " + userId + "is not found");
           }
        }
        catch(SQLException e){

        }
        return null;
    }

    }
