package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ChatService extends Remote {
    void sendMessage(int playerId, String message) throws RemoteException;
}
