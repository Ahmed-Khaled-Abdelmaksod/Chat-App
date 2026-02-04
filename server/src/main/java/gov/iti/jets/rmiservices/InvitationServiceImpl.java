package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.*;
import gov.iti.jets.dto.InvitationDto;
import gov.iti.jets.entity.Contact;
import gov.iti.jets.entity.Invitation;
import gov.iti.jets.enums.InvitationStatus;
import gov.iti.jets.entity.User;
import gov.iti.jets.interfaces.InvitationService;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.util.OnlineUserManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InvitationServiceImpl extends UnicastRemoteObject implements InvitationService {
    private final InvitationDao invitationDao;
    private final ContactDao contactDao;
    public InvitationServiceImpl() throws RemoteException {
        super();
        this.invitationDao = InvitationDaoImpl.getInstance();
        this.contactDao = ContactDaoImpl.getInstance();
    }

    @Override
    public Long createInvitation(InvitationDto dto) throws SQLException , RemoteException {

        Invitation invitation = new Invitation();
        invitation.setSenderId(dto.getSenderId());
        invitation.setPhoneNumber(dto.getPhoneNumber());
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setCreatedAt(LocalDateTime.now());

        Long userId = null;
        String phone = null;

        Optional<User> user1 = UserDaoImpl.getInstance().findByPhone(dto.getPhoneNumber());
        if(user1.isPresent()){
            userId = user1.get().getId();
        }
        else{
            return -1L;
            //throw new UserNotFoundException("couldn't find user with Phonenumber: "+ phone);
        }

        Optional<User> user2 = UserDaoImpl.getInstance().findById(dto.getSenderId());
        if(user2.isPresent()){
            phone = user2.get().getPhoneNumber();
            Optional<Invitation> reverseInvitation = invitationDao.findBySenderId_Phone(userId,phone);
            if(reverseInvitation.isPresent()){
                updateStatus(reverseInvitation.get().getId(), InvitationStatus.ACCEPTED);

                return  -100L;
            }
        }

        Long invitationId = invitationDao.createInvitation(invitation);
        dto.setId(invitationId);
        dto.setSenderName(UserDaoImpl.getInstance().findById(dto.getSenderId()).get().getFirstName());

        ClientConnection receiverCallBack = OnlineUserManager.getInstance().getClient(dto.getPhoneNumber());
        if(receiverCallBack != null){
            receiverCallBack.receiveInvitation(dto);
        }


        return invitationId;
    }


    @Override
    public List<InvitationDto> getPendingInvitations(String phoneNumber) throws SQLException, RemoteException  {
        List<InvitationDto> invitationDtoList = new ArrayList<>();
        List<Invitation> invitationList = invitationDao.findPendingByPhone(phoneNumber);
        if(invitationList.isEmpty()){
            System.out.println("list is empty");
        }
        else{
            System.out.println("list not empty");

        }
        for(Invitation invitation: invitationList){
                InvitationDto invitationDto = new InvitationDto();
                Optional<User> user = UserDaoImpl.getInstance().findById(invitation.getSenderId());
                invitationDto.setId(invitation.getId());
                invitationDto.setSenderId(invitation.getSenderId());
                invitationDto.setCreatedAt(invitation.getCreatedAt());
                if(user.isPresent()) {
                    invitationDto.setSenderName(user.get().getFirstName());
                    invitationDto.setPhoneNumber(user.get().getPhoneNumber());
                }
                invitationDtoList.add(invitationDto);

        }
        return invitationDtoList;
    }


    public void updateStatus(Long invitationId, InvitationStatus status) throws SQLException, RemoteException {
        Invitation invitation= invitationDao.findById(invitationId).get();
        User user = UserDaoImpl.getInstance().findByPhone(invitation.getPhoneNumber()).get();

        invitationDao.updateStatus(invitationId,status);

        if(status == InvitationStatus.ACCEPTED){
            Contact contact1 = new Contact();
            contact1.setContactId(user.getId());
            contact1.setOwnerId(invitation.getSenderId());

            Contact contact2 = new Contact();
            contact2.setContactId(invitation.getSenderId());
            contact2.setOwnerId(user.getId());

            contactDao.save(contact1);
            contactDao.save(contact2);
        }



    }

    @Override
    public void ping() throws RemoteException {

    }

}
