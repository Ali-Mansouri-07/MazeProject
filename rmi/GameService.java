package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface GameService extends Remote {
    int connect(String playerName, ChatClientCallback callback) throws RemoteException;
    void disconnect(int playerId) throws RemoteException;
    String[] getMaze() throws RemoteException;
}