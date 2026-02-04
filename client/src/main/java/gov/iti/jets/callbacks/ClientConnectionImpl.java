package gov.iti.jets.callbacks;

import gov.iti.jets.controller.ContactsController;
import gov.iti.jets.dto.*;
import gov.iti.jets.enums.UserStatus;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.util.NotificationsManager;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.Objects;
import java.util.function.Consumer;

public class ClientConnectionImpl extends UnicastRemoteObject implements ClientConnection {

    private static ClientConnectionImpl instance;
    private final List<Consumer<BaseMessageDto>> messageListeners = new ArrayList<>();
    private final List<BiConsumer<String, UserStatus>> statusListeners = new ArrayList<>();
    private final List<Consumer<ChatDto>> newGroupListeners = new ArrayList<>();

    private ClientConnectionImpl() throws RemoteException {
        super();
    }

    public static synchronized ClientConnectionImpl getInstance() {
        if (instance == null) {
            try {
                instance = new ClientConnectionImpl();
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        return instance;
    }

    public void addMessageListener(Consumer<BaseMessageDto> listener) {
        messageListeners.add(listener);
    }

    public void removeMessageListener(Consumer<BaseMessageDto> listener) {
        messageListeners.remove(listener);
    }

    public void addStatusListener(BiConsumer<String, UserStatus> listener) {
        statusListeners.add(listener);
    }

    public void removeStatusListener(BiConsumer<String, UserStatus> listener) {
        statusListeners.remove(listener);
    }

    public void addNewGroupListener(Consumer<ChatDto> listener) {
        newGroupListeners.add(listener);
    }

    public void removeNewGroupListener(Consumer<ChatDto> listener) {
        newGroupListeners.remove(listener);
    }

    @Override
    public void receivePrivateMessage(BaseMessageDto messageDto) throws RemoteException {
        System.out.println("Message received: " + messageDto.getContent() + " from " + messageDto.getSenderName());
        if (!Objects.equals(messageDto.getChatId(), UserSession.getInstance().getCurrentOpenedChat())) {
            NotificationsManager.showNotification("a message received from " + messageDto.getSenderName(),
                    messageDto.getContent());
        }
        // Notify listeners on JavaFX Application Thread
        Platform.runLater(() -> {
            for (Consumer<BaseMessageDto> listener : messageListeners) {
                listener.accept(messageDto);
            }
        });
    }

    @Override
    public void receiveGroupMessage(GroupMessageDto messageDto) throws RemoteException {
        System.out
                .println("Group Message received: " + messageDto.getContent() + " from " + messageDto.getSenderPhone());

        if (!Objects.equals(messageDto.getChatId(), UserSession.getInstance().getCurrentOpenedChat())) {
            NotificationsManager.showNotification(messageDto.getGroupName() + " : " + messageDto.getSenderName(),
                    messageDto.getContent());

        }

        // Notify listeners on JavaFX Application Thread
        Platform.runLater(() -> {
            for (Consumer<BaseMessageDto> listener : messageListeners) {
                listener.accept(messageDto);
            }
        });
    }

    @Override
    public void receiveAnnouncement(AnnouncementDto announcementDto) throws RemoteException {
        Platform.runLater(() -> {
            NotificationsManager.showNotification(announcementDto.getTitle(), announcementDto.getTitle());
        });
        System.out.println("Announce title : " + announcementDto.getTitle());
        System.out.println("Announce content : " + announcementDto.getContent());
    }

    @Override
    public void receiveContactStatusUpdate(String contactPhone, String contactName, UserStatus newStatus,
            boolean isOnlineOfflineEvent) throws RemoteException {
        System.out.println("Status update: " + contactName + " (" + contactPhone + ") is now " + newStatus
                + " [isOnlineOfflineEvent=" + isOnlineOfflineEvent + "]");
        // NotificationsManager.showNotification(contactName, newStatus.name());
        Platform.runLater(() -> {
            if (isOnlineOfflineEvent) {
                if (newStatus == UserStatus.OFFLINE) {
                    NotificationsManager.showNotification("Contact Offline", contactName + " is now offline");
                } else {
                    NotificationsManager.showNotification("Contact Online", contactName + " is now online");
                }
            }

            for (BiConsumer<String, UserStatus> listener : statusListeners) {
                listener.accept(contactPhone, newStatus);
            }
        });
    }

    @Override
    public void receiveInvitation(InvitationDto invitationDto) throws RemoteException {
        System.out.println("Friend Request received from: " + invitationDto.getSenderName());
        NotificationsManager.showNotification("Friend Request received ",
                "You received a friend request from: " + invitationDto.getSenderName());
    }

    @Override
    public void receiveAcceptedFriendRequest(InvitationDto invitationDto) throws RemoteException, SQLException {
        System.out.println(invitationDto.getReceiverName());
        Platform.runLater(() -> {
            // Call the method that loads your contacts
            try {
                ContactsController.getInstance().refreshContactsList();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
            NotificationsManager.showNotification("Friend Request Accepted ",
                    invitationDto.getReceiverName() + " with phone: " + invitationDto.getPhoneNumber()
                            + " accepted your friend request\n You are now contacts");

        });
    }

    @Override
    public void receiveNewGroupChat(ChatDto chatDto) throws RemoteException {
        System.out.println("New group chat received: " + chatDto.getName());
        NotificationsManager.showNotification("New Group", "You were added to group: " + chatDto.getName());

        Platform.runLater(() -> {
            for (Consumer<ChatDto> listener : newGroupListeners) {
                listener.accept(chatDto);
            }
        });
    }

    /**
     * Adds a new group chat to the list without showing a notification.
     * Used by the group creator to refresh their own chat list.
     */
    public void addNewGroupToList(ChatDto chatDto) {
        System.out.println("Adding new group to list: " + chatDto.getName());
        Platform.runLater(() -> {
            for (Consumer<ChatDto> listener : newGroupListeners) {
                listener.accept(chatDto);
            }
        });
    }
}
