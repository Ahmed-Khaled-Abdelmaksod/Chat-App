package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.*;
import gov.iti.jets.dto.InvitationDto;
import gov.iti.jets.entity.Contact;
import gov.iti.jets.entity.Invitation;
import gov.iti.jets.enums.InvitationStatus;
import gov.iti.jets.entity.User;
import gov.iti.jets.interfaces.InvitationService;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.util.EmailUtil;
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
    private final UserDao userDao;
    public InvitationServiceImpl() throws RemoteException {
        super();
        this.invitationDao = InvitationDaoImpl.getInstance();
        this.contactDao = ContactDaoImpl.getInstance();
        this.userDao = UserDaoImpl.getInstance();
    }

    @Override
    public Long createInvitation(InvitationDto dto) throws SQLException , RemoteException {

        Invitation invitation = new Invitation();
        invitation.setSenderId(dto.getSenderId());
        invitation.setPhoneNumber(dto.getPhoneNumber());
        invitation.setStatus(InvitationStatus.PENDING);
        invitation.setCreatedAt(LocalDateTime.now());

        Long recipentUserId = null;
        String recipentPhone = null;
        String senderPhone = null;
        Long senderUserId = null;

        Optional<User> recipent_user = userDao.findByPhone(dto.getPhoneNumber());
        if(recipent_user.isPresent()){
            recipentUserId = recipent_user.get().getId();
            recipentPhone = recipent_user.get().getPhoneNumber();
            if(recipentUserId .equals(dto.getSenderId())){
                System.out.println("You can't send an invitation to yourself!");
                return -500L;
            }
        }
        else{
            return -1L;
            //throw new UserNotFoundException("couldn't find user with Phonenumber: "+ phone);
        }

        Optional<User> senderUser = userDao.findById(dto.getSenderId());
        if(senderUser.isPresent()) {
            senderUserId = senderUser.get().getId();
            senderPhone = senderUser.get().getPhoneNumber();

            Optional<Invitation> duplicateInvitation =
                    invitationDao.findBySenderId_Phone(senderUserId, recipentPhone);

            if(duplicateInvitation.isPresent()){
                if(duplicateInvitation.get().getStatus() == InvitationStatus.PENDING){
                    System.out.println("You already sent an invitation to that user");
                    return -200L;
                }
                else if(duplicateInvitation.get().getStatus() == InvitationStatus.ACCEPTED){
                    System.out.println("You are already contacts with that user");
                    return -300L;
                }
            }

            Optional<Invitation> reverseInvitation = invitationDao.findBySenderId_Phone(recipentUserId, senderPhone);
            if (reverseInvitation.isPresent()) {
                if (reverseInvitation.get().getStatus() == InvitationStatus.PENDING) {
                    updateStatus(reverseInvitation.get().getId(), InvitationStatus.ACCEPTED);
                    return -100L;
                } else if (reverseInvitation.get().getStatus() == InvitationStatus.ACCEPTED) {
                    System.out.println("You are already contacts with that user");
                    return -300L;
                }
            }
        }


        Long invitationId = invitationDao.createInvitation(invitation);
        dto.setId(invitationId);
        dto.setSenderName(senderUser.get().getFirstName());
        dto.setRecipentEmail(recipent_user.get().getEmail());
        dto.setReceiverName(recipent_user.get().getFirstName());

        EmailUtil.sendInvitationEmail(dto);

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
        User receiver = UserDaoImpl.getInstance().findByPhone(invitation.getPhoneNumber()).get();
        User sender = UserDaoImpl.getInstance().findById(invitation.getSenderId()).get();

        InvitationDto dto = new InvitationDto();
        dto.setPhoneNumber(receiver.getPhoneNumber());
        dto.setReceiverName(receiver.getFirstName());
        dto.setId(invitationId);

        invitationDao.updateStatus(invitationId,status);

        if(status == InvitationStatus.ACCEPTED){
            Contact contact1 = new Contact();
            contact1.setContactId(receiver.getId());
            contact1.setOwnerId(invitation.getSenderId());

            Contact contact2 = new Contact();
            contact2.setContactId(invitation.getSenderId());
            contact2.setOwnerId(receiver.getId());

            contactDao.save(contact1);
            contactDao.save(contact2);

            ClientConnection receiverCallBack = OnlineUserManager.getInstance().getClient(sender.getPhoneNumber());
            if(receiverCallBack != null){
                receiverCallBack.receiveAcceptedFriendRequest(dto);
            }
        }
    }

    @Override
    public void deleteInvitation(Long id) throws SQLException, RemoteException {
        invitationDao.deleteInvitation(id);
    }

    @Override
    public void ping() throws RemoteException {

    }

}
