package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.*;
import gov.iti.jets.dto.GroupChatDto;
import gov.iti.jets.dto.AttachmentDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.entity.*;
import gov.iti.jets.interfaces.ConversationService;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.mapper.ContactMessageMapper;
import gov.iti.jets.util.OnlineUserManager;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ConversationServiceImpl extends UnicastRemoteObject implements ConversationService {
    public ConversationServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public void registerClient(String phone, ClientConnection client) throws RemoteException {
        OnlineUserManager.getInstance().insertClient(phone, client);
    }

    @Override
    public void unregisterClient(String phone) throws RemoteException {
        OnlineUserManager.getInstance().removeClient(phone);
    }

    @Override
    public void sendPrivateMessage(PrivateMessageDto messageDto) throws RemoteException {
        ContactMessage contactMessage = ContactMessageMapper.toEntity(messageDto);
        try {
            ContactMessageDaoImpl.getInstance().save(contactMessage);
            // Update DTO with generated ID
            messageDto.setMessageId(contactMessage.getId());
        } catch (SQLException e) {
            System.err.println("Error in database in saving a contact message method");
            e.printStackTrace();
        }

        ClientConnection receiver = OnlineUserManager.getInstance().getClient(messageDto.getReciverPhone());
        if (receiver != null) {
            receiver.receivePrivateMessage(messageDto);
        }
    }

    @Override
    public void sendGroupMessage(GroupMessageDto groupMessageDto) throws RemoteException, SQLException {
        System.out.println("reached here");
        long groupId = groupMessageDto.getChatId();
        System.out.println("group id" + groupId);

        GroupParticipantsDao groupParticipantsDao = GroupParticipantsDaoImpl.getInstance();
        List<GroupParticipant> groupParticipants = groupParticipantsDao.findGroupParticipants(groupId);
        UserDao userDao = UserDaoImpl.getInstance();
        Long senderId = groupMessageDto.getSenderId();
        System.out.println("sender id" + senderId);

        // Fetch sender info to populate name for receivers
        Optional<User> senderOpt = userDao.findById(senderId);
        if (senderOpt.isPresent()) {
            User sender = senderOpt.get();
            groupMessageDto.setSenderName(sender.getFirstName() + " " + sender.getLastName());
            groupMessageDto.setSenderPhone(sender.getPhoneNumber()); // Ensure phone is set too
        }

        for(GroupParticipant groupParticipant: groupParticipants) {
            //Solve N+1 Query problem and optimize it
            Long receiverId = groupParticipant.getUserId();
            System.out.println("receiver id" + receiverId);


            if(receiverId.equals(senderId)) continue;
            Optional<User> user = userDao.findById(receiverId);
            if(user.isEmpty()){
                System.out.println("Can't Retreive GroupParticipant User");
                continue;
            }
            String receiverPhone = user.get().getPhoneNumber();
            ClientConnection receiver = OnlineUserManager.getInstance().getClient(receiverPhone);
            if (receiver != null) {
                receiver.receiveGroupMessage(groupMessageDto);
            }
        }
            GroupMessage groupMessage = ContactMessageMapper.toEntity(groupMessageDto);
            try {
                GroupMessageDaoImpl.getInstance().save(groupMessage);
            } catch (SQLException e) {
                System.err.println("Error in database in saving a group message method");
            }
        }

    @Override
    public Long createGroup(GroupChatDto dto) throws RemoteException, SQLException {
        //System.out.println("Creating group now");
        GroupChats groupChat = new GroupChats();
        groupChat.setName(dto.getName());
        groupChat.setDescription(dto.getDescription());
        groupChat.setCreatedBy(dto.getCreatedBy());
        Long groupId = GroupChatsDaoImpl.getInstance().save(groupChat);

        //System.out.println("Group id : " + groupId);
        if(groupId != null) {
            GroupParticipant groupParticipant = new GroupParticipant();
            for (Long userId : dto.getParticpants()) {
                if(userId == dto.getCreatedBy()) groupParticipant.setRole(GroupParticipantRole.OWNER);
                else groupParticipant.setRole(GroupParticipantRole.MEMBER);
                groupParticipant.setGroupId(groupId);
                groupParticipant.setUserId(userId);
                GroupParticipantsDaoImpl.getInstance().save(groupParticipant);
            }
        }
        else{
            System.out.println("Error Creating the group");
        }
        return groupId;
    }

    @Override
    public void ping() throws RemoteException {

    }
}
