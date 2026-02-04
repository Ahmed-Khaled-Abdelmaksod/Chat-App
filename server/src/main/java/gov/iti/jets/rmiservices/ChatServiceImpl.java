package gov.iti.jets.rmiservices;

import gov.iti.jets.commonutil.FileUtil;
import gov.iti.jets.dao.*;
import gov.iti.jets.dto.*;
import gov.iti.jets.entity.*;
import gov.iti.jets.interfaces.ChatServiceInt;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.mapper.AnnouncmentMapper;
import gov.iti.jets.mapper.ContactMessageMapper;
import gov.iti.jets.service.ContactMessageService;

import java.io.IOException;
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

                    String url = otherUser.getPictureUrl();
                    byte[] pic = FileUtil.loadFile(url);

                    dto.setProfileImage(pic);
                    dto.setProfileImageUrl(url);
                    dto.setReceiverBio(otherUser.getBio());

                    dto.setGroup(false);
                    dto.setTimestamp(chat.getCreatedAt());

                    // Map Status
                    dto.setStatus(otherUser.getBio());
                    dto.setUserStatus(mapUserStatus(otherUser.getStatus()));
                    dto.setReceiverPhone(otherUser.getPhoneNumber());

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
                    dto.setProfileImageUrl(null); // No group image in entity yet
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
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return chatDtos;
    }

    @Override
    public List<PrivateMessageDto> getMessagesByChatId(long chatId, long requesterId) throws RemoteException {
        List<PrivateMessageDto> messageDtos = new ArrayList<>();

        try {
            // Get the chat to find both participants
            Optional<ContactChat> chatOpt = contactChatDao.findById(chatId);
            if (chatOpt.isEmpty()) {
                throw new RemoteException("Chat not found: " + chatId);
            }
            ContactChat chat = chatOpt.get();

            // Get phone numbers for both participants
            long otherUserId = (chat.getFirstUserId() == requesterId)
                    ? chat.getSecondUserId()
                    : chat.getFirstUserId();

            Optional<User> requesterOpt = userDao.findById(requesterId);
            Optional<User> otherOpt = userDao.findById(otherUserId);

            String requesterPhone = requesterOpt.map(User::getPhoneNumber).orElse("");
            String otherPhone = otherOpt.map(User::getPhoneNumber).orElse("");

            // Get all messages for this chat
            List<ContactMessage> messages = ContactMessageService.getInstance()
                    .findAllByChatId(chatId);

            // Map each message to DTO
            for (ContactMessage msg : messages) {
                String senderPhone = (msg.getSenderId() == requesterId) ? requesterPhone : otherPhone;
                String receiverPhone = (msg.getSenderId() == requesterId) ? otherPhone : requesterPhone;

                PrivateMessageDto dto = ContactMessageMapper.toDto(msg, senderPhone, receiverPhone);
                dto.setMessageId(msg.getId());
                messageDtos.add(dto);
            }

        } catch (SQLException e) {
            throw new RemoteException("Database error fetching messages", e);
        }

        return messageDtos;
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

    @Override
    public ChatDto getOrCreateChat(long userId, long contactId) throws RemoteException {
        try {
            // Find existing chat between these two users
            Optional<ContactChat> existingChat = contactChatDao.findByBothUsers(userId, contactId);

            ContactChat chat;
            if (existingChat.isPresent()) {
                chat = existingChat.get();
            } else {
                // Create new chat
                chat = contactChatDao.create(userId, contactId);
            }

            // Get contact user info to build ChatDto
            Optional<User> contactOpt = userDao.findById(contactId);
            if (contactOpt.isEmpty()) {
                throw new RemoteException("Contact user not found: " + contactId);
            }
            User contact = contactOpt.get();

            // Build ChatDto
            ChatDto dto = new ChatDto();
            dto.setChatId(chat.getContactChatId());
            dto.setName(contact.getFirstName() + " " + contact.getLastName());

            String url = contact.getPictureUrl();
            byte[] pic = FileUtil.loadFile(url);

            dto.setProfileImage(pic);

            dto.setGroup(false);
            dto.setTimestamp(chat.getCreatedAt());
            dto.setStatus(contact.getBio());
            dto.setUserStatus(mapUserStatus(contact.getStatus()));
            dto.setReceiverPhone(contact.getPhoneNumber());

            // Get last message if any
            Optional<ContactMessage> lastMsgOpt = contactMessageDao.findLastMessageByChatId(chat.getContactChatId());
            if (lastMsgOpt.isPresent()) {
                dto.setLastMessage(lastMsgOpt.get().getContent());
            } else {
                dto.setLastMessage("No messages yet");
            }

            return dto;
        } catch (SQLException e) {
            throw new RemoteException("Database error getting or creating chat", e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<gov.iti.jets.dto.GroupMessageDto> getGroupMessages(long groupId) throws RemoteException {
        List<gov.iti.jets.dto.GroupMessageDto> messageDtos = new ArrayList<>();
        try {
            List<GroupMessage> messages = groupMessageDao.findByGroupId(groupId);

            for (GroupMessage msg : messages) {
                GroupMessageDto dto = new GroupMessageDto();
                dto.setGroupChatId(msg.getGroupId());
                dto.setSenderId(msg.getSenderId());
                dto.setContent(msg.getContent());

                if(msg.getResourceId() > 0){
                    Optional<Attachment> attachmentOptional = AttachmentDaoImpl.getInstance().findById(msg.getResourceId());
                    if(attachmentOptional.isPresent()){
                        Attachment attachment = attachmentOptional.get();

                        byte[] bytesArr = FileUtil.loadFile(attachment.getFilePath());

                        dto.setAttachmentDto(
                                new AttachmentDto(
                                        attachment.getId(),
                                        attachment.getName(),
                                        attachment.getMimeType(),
                                        bytesArr
                                )
                        );
                    }

                }

                // timestamp to LocalDateTime
                if (msg.getSentAt() != null) {
                    dto.setSentAt(msg.getSentAt().toLocalDateTime());
                }

                // Map sender phone and name
                Optional<User> senderOpt = userDao.findById(msg.getSenderId());
                if (senderOpt.isPresent()) {
                    dto.setSenderPhone(senderOpt.get().getPhoneNumber());
                    dto.setSenderName(senderOpt.get().getFirstName() + " " + senderOpt.get().getLastName());
                } else {
                    dto.setSenderPhone("Unknown");
                    dto.setSenderName("Unknown User");
                }

                messageDtos.add(dto);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RemoteException("Error fetching group messages", e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return messageDtos;
    }

    @Override
    public List<AnnouncementDto> getAllAnnouncement() throws RemoteException {
        List<AnnouncementDto> announcementDtos = new ArrayList<>();
        AnnouncementDao announcementDao = AnnouncementDaoImpl.getInstance();
        announcementDao.findAll().forEach(announcement ->
                announcementDtos.add(AnnouncmentMapper.toDto(announcement)));
        return announcementDtos;
    }
}
