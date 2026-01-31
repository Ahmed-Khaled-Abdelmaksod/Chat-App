package gov.iti.jets.rmiservices;

import gov.iti.jets.dao.*;
import gov.iti.jets.dto.ChatDto;
import gov.iti.jets.entity.ContactChat;
import gov.iti.jets.entity.ContactMessage;
import gov.iti.jets.entity.GroupChats;
import gov.iti.jets.entity.GroupParticipant;
import gov.iti.jets.entity.User;
import gov.iti.jets.interfaces.ChatServiceInt;
import gov.iti.jets.enums.UserStatus;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ChatServiceImpl extends UnicastRemoteObject implements ChatServiceInt {

    private final transient ContactChatDao contactChatDao;
    private final transient GroupParticipantsDao groupParticipantsDao;
    private final transient GroupChatsDao groupChatsDao;
    private final transient UserDao userDao;
    private final transient ContactMessageDao contactMessageDao;
    private final transient GroupMessageDao groupMessageDao;

    public ChatServiceImpl() throws RemoteException {
        super();
        this.contactChatDao = ContactChatDaoImpl.getInstance();
        this.groupParticipantsDao = GroupParticipantsDaoImpl.getInstance();
        this.groupChatsDao = GroupChatsDaoImpl.getInstance();
        this.userDao = UserDaoImpl.getInstance();
        this.contactMessageDao = ContactMessageDaoImpl.getInstance();
        this.groupMessageDao = GroupMessageDaoImpl.getInstance();
    }

    @Override
    public List<ChatDto> getAllChats(long userId) throws RemoteException {
        List<ChatDto> chatDtos = new ArrayList<>();

        try {
            // 1. Get Direct Chats
            List<ContactChat> directChats = contactChatDao.findAllByParticipant(userId);
            for (ContactChat chat : directChats) {
                long otherUserId = (chat.getFirstUserId() == userId) ? chat.getSecondUserId() : chat.getFirstUserId();
                Optional<User> otherUserOpt = userDao.findById(otherUserId);

                if (otherUserOpt.isPresent()) {
                    User otherUser = otherUserOpt.get();
                    ChatDto dto = new ChatDto();
                    dto.setChatId(chat.getContactChatId());
                    dto.setName(otherUser.getFirstName() + " " + otherUser.getLastName());
                    dto.setImage(otherUser.getPictureUrl());
                    dto.setGroup(false);
                    dto.setTimestamp(chat.getCreatedAt());

                    // Map Status
                    dto.setStatus(otherUser.getBio());
                    dto.setUserStatus(mapUserStatus(otherUser.getStatus()));

                    // Fetch last message
                    Optional<ContactMessage> lastMsgOpt = contactMessageDao
                            .findLastMessageByChatId(chat.getContactChatId());
                    if (lastMsgOpt.isPresent()) {
                        dto.setLastMessage(lastMsgOpt.get().getContent());
                        if (lastMsgOpt.get().getSentAt().after(dto.getTimestamp())) {
                            dto.setTimestamp(lastMsgOpt.get().getSentAt());
                        }
                    } else {
                        dto.setLastMessage("No messages yet");
                    }

                    chatDtos.add(dto);
                }
            }

            // 2. Get Group Chats
            List<GroupParticipant> participants = groupParticipantsDao.findByUserId(userId);
            for (GroupParticipant participant : participants) {
                Optional<GroupChats> groupOpt = groupChatsDao.findById(participant.getGroupId());
                if (groupOpt.isPresent()) {
                    GroupChats group = groupOpt.get();
                    ChatDto dto = new ChatDto();
                    dto.setChatId(group.getId());
                    dto.setName(group.getName());
                    dto.setImage(null); // No group image in entity yet
                    dto.setGroup(true);
                    dto.setTimestamp(group.getCreatedAt());
                    dto.setStatus(group.getDescription());
                    dto.setUserStatus(UserStatus.OFFLINE); // Groups don't have status

                    // Fetch last message
                    Optional<gov.iti.jets.entity.GroupMessage> lastMsgOpt = groupMessageDao
                            .findLastMessageByGroupId(group.getId());
                    if (lastMsgOpt.isPresent()) {
                        dto.setLastMessage(lastMsgOpt.get().getContent());
                        if (lastMsgOpt.get().getSentAt().after(dto.getTimestamp())) {
                            dto.setTimestamp(lastMsgOpt.get().getSentAt());
                        }
                    } else {
                        dto.setLastMessage("No messages yet");
                    }

                    chatDtos.add(dto);
                }
            }

            // 3. Sort by timestamp descending
            chatDtos.sort(Comparator.comparing(ChatDto::getTimestamp).reversed());

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Database error fetching chats", e);
        }

        return chatDtos;
    }

    private UserStatus mapUserStatus(gov.iti.jets.enums.UserStatus entityStatus) {
        if (entityStatus == null)
            return UserStatus.OFFLINE;
        switch (entityStatus) {
            case ONLINE_AVAILABLE:
                return UserStatus.ONLINE_AVAILABLE;
            case ONLINE_AWAY:
                return UserStatus.ONLINE_AWAY;
            case ONLINE_BUSY:
                return UserStatus.ONLINE_BUSY;
            default:
                return UserStatus.OFFLINE;
        }
    }
}
