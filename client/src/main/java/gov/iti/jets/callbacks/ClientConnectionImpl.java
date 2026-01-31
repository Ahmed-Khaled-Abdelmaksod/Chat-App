package gov.iti.jets.callbacks;

import gov.iti.jets.dto.GroupMessageDto;
import gov.iti.jets.dto.PrivateMessageDto;
import gov.iti.jets.interfaces.clientcallbacks.ClientConnection;
import javafx.application.Platform;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ClientConnectionImpl extends UnicastRemoteObject implements ClientConnection {

    private static ClientConnectionImpl instance;
    private final List<Consumer<PrivateMessageDto>> messageListeners = new ArrayList<>();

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

    public void addMessageListener(Consumer<PrivateMessageDto> listener) {
        messageListeners.add(listener);
    }

    public void removeMessageListener(Consumer<PrivateMessageDto> listener) {
        messageListeners.remove(listener);
    }

    @Override
    public void receivePrivateMessage(PrivateMessageDto messageDto) throws RemoteException {
        System.out.println("Message received: " + messageDto.getContent() + " from " + messageDto.getSenderPhone());

        // Notify listeners on JavaFX Application Thread
        Platform.runLater(() -> {
            for (Consumer<PrivateMessageDto> listener : messageListeners) {
                listener.accept(messageDto);
            }
        });
    }

    @Override
    public void receiveGroupMessage(GroupMessageDto messageDto) throws RemoteException {
        System.out.println("Group Message received: " + messageDto.getContent() + " from " + messageDto.getSenderPhone());
    }
}
