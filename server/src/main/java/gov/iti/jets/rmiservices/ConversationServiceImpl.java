package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.*;
import gov.iti.jets.dto.GroupChatDto;
import gov.iti.jets.dto.AttachmentDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.entity.*;
import gov.iti.jets.entity.Contact;
import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.entity.GroupMessage;
import gov.iti.jets.entity.GroupParticipant;
import gov.iti.jets.entity.User;
import gov.iti.jets.enums.UserStatus;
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

    private static final UserDao userDao = UserDaoImpl.getInstance();
    private static final ContactDao contactDao = ContactDaoImpl.getInstance();

    public ConversationServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public void registerClient(String phone, ClientConnection client) throws RemoteException {
        OnlineUserManager.getInstance().insertClient(phone, client);

        // Update user status
        try {
            Optional<User> userOpt = userDao.findByPhone(phone);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                UserStatus status = user.getStatus();

                if (status == null || status == UserStatus.OFFLINE) {
                    status = UserStatus.ONLINE_AVAILABLE;
                    userDao.updateUserStatus(user.getId(), status);
                }
                String userName = user.getFirstName() + " " + user.getLastName();

                // (isOnlineOfflineEvent=true for login)
                broadcastStatusToContacts(user.getId(), phone, userName, status, true);
            }
        } catch (SQLException e) {
            System.err.println("Error broadcasting online status: " + e.getMessage());
        }
    }

    @Override
    public void unregisterClient(String phone) throws RemoteException {
        OnlineUserManager.getInstance().removeClient(phone);

        // Update user status to OFFLINE and notify contacts
        try {
            Optional<User> userOpt = userDao.findByPhone(phone);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                userDao.updateUserStatus(user.getId(), UserStatus.OFFLINE);
                String userName = user.getFirstName() + " " + user.getLastName();

                // (isOnlineOfflineEvent=true for logout)
                broadcastStatusToContacts(user.getId(), phone, userName, UserStatus.OFFLINE, true);
            }
        } catch (SQLException e) {
            System.err.println("Error broadcasting offline status: " + e.getMessage());
        }
    }

    @Override
    public void updateMyStatus(String phone, UserStatus newStatus) throws RemoteException {
        try {
            Optional<User> userOpt = userDao.findByPhone(phone);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                userDao.updateUserStatus(user.getId(), newStatus);
                String userName = user.getFirstName() + " " + user.getLastName();

                // (isOnlineOfflineEvent=false for mode change)
                broadcastStatusToContacts(user.getId(), phone, userName, newStatus, false);
            }
        } catch (SQLException e) {
            System.err.println("Error updating and broadcasting status: " + e.getMessage());
        }
    }

    private void broadcastStatusToContacts(Long userId, String phone, String userName,
            UserStatus status, boolean isOnlineOfflineEvent) {
        try {
            List<Contact> contacts = contactDao.findAllContacts(userId);
            for (Contact contact : contacts) {
                Optional<User> contactUserOpt = userDao.findById(contact.getContactId());
                if (contactUserOpt.isPresent()) {
                    String contactPhone = contactUserOpt.get().getPhoneNumber();
                    ClientConnection contactClient = OnlineUserManager.getInstance().getClient(contactPhone);
                    if (contactClient != null) {
                        try {
                            contactClient.receiveContactStatusUpdate(phone, userName, status, isOnlineOfflineEvent);
                        } catch (RemoteException e) {
                            System.err.println("Failed to notify contact " + contactPhone + ": " + e.getMessage());
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching contacts for broadcast: " + e.getMessage());
        }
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

        for (GroupParticipant groupParticipant : groupParticipants) {
            // Solve N+1 Query problem and optimize it
            Long receiverId = groupParticipant.getUserId();
            System.out.println("receiver id" + receiverId);

            if (receiverId.equals(senderId))
                continue;
            Optional<User> user = userDao.findById(receiverId);
            if (user.isEmpty()) {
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
        // System.out.println("Creating group now");
        GroupChats groupChat = new GroupChats();
        groupChat.setName(dto.getName());
        groupChat.setDescription(dto.getDescription());
        groupChat.setCreatedBy(dto.getCreatedBy());
        Long groupId = GroupChatsDaoImpl.getInstance().save(groupChat);

        // System.out.println("Group id : " + groupId);
        if (groupId != null) {
            GroupParticipant groupParticipant = new GroupParticipant();
            for (Long userId : dto.getParticpants()) {
                if (userId == dto.getCreatedBy())
                    groupParticipant.setRole(GroupParticipantRole.OWNER);
                else
                    groupParticipant.setRole(GroupParticipantRole.MEMBER);
                groupParticipant.setGroupId(groupId);
                groupParticipant.setUserId(userId);
                GroupParticipantsDaoImpl.getInstance().save(groupParticipant);
            }

            // Notify all online participants about the new group
            notifyGroupParticipants(groupId, dto);
        } else {
            System.out.println("Error Creating the group");
        }
        return groupId;
    }

    /**
     * Notifies all online group participants that they have been added to a new
     * group.
     */
    private void notifyGroupParticipants(Long groupId, GroupChatDto dto) {
        // Build ChatDto to send to clients
        gov.iti.jets.dto.ChatDto chatDto = new gov.iti.jets.dto.ChatDto();
        chatDto.setChatId(groupId);
        chatDto.setName(dto.getName());
        chatDto.setGroup(true);
        chatDto.setLastMessage("No messages yet");
        chatDto.setStatus(dto.getDescription());
        chatDto.setTimestamp(new java.sql.Timestamp(System.currentTimeMillis()));

        // Notify each online participant (except the creator)
        for (Long userId : dto.getParticpants()) {
            // Skip the creator - they already know about the group
            if (userId.equals(dto.getCreatedBy())) {
                continue;
            }
            try {
                Optional<User> userOpt = userDao.findById(userId);
                if (userOpt.isPresent()) {
                    String phone = userOpt.get().getPhoneNumber();
                    ClientConnection client = OnlineUserManager.getInstance().getClient(phone);
                    if (client != null) {
                        client.receiveNewGroupChat(chatDto);
                        System.out.println("Notified user " + phone + " about new group: " + dto.getName());
                    }
                }
            } catch (Exception e) {
                System.err.println("Failed to notify user " + userId + " about new group: " + e.getMessage());
            }
        }
    }

    @Override
    public void ping() throws RemoteException {

    }
}
