package gov.iti.jets.callbacks;

import gov.iti.jets.dto.AnnouncementDto;
import gov.iti.jets.dto.BaseMessageDto;
import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import gov.iti.jets.model.UserSession;
import gov.iti.jets.util.NotificationsManager;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class ClientConnectionImpl extends UnicastRemoteObject implements ClientConnection {

    private static ClientConnectionImpl instance;
    private final List<Consumer<BaseMessageDto>> messageListeners = new ArrayList<>();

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

    @Override
    public void receivePrivateMessage(BaseMessageDto messageDto) throws RemoteException {
        System.out.println("Message received: " + messageDto.getContent() + " from " + messageDto.getSenderName());
        if(!Objects.equals(messageDto.getChatId(), UserSession.getInstance().getCurrentOpenedChat())) {
            NotificationsManager.showNotification("a message received from " + messageDto.getSenderName(),messageDto.getContent());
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
        System.out.println("Group Message received: " + messageDto.getContent() + " from " + messageDto.getSenderPhone());

        if(!Objects.equals(messageDto.getChatId(),UserSession.getInstance().getCurrentOpenedChat())) {
            NotificationsManager.showNotification(messageDto.getGroupName() + " : " + messageDto.getSenderName(),messageDto.getContent());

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
            NotificationsManager.showNotification(announcementDto.getTitle(),announcementDto.getTitle());
        });
        System.out.println("Announce title : " + announcementDto.getTitle());
        System.out.println("Announce content : " + announcementDto.getContent());
    }
}
