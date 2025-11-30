package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ChatClientCallback extends Remote {
    void deliverChat(String fromPlayer, String message) throws RemoteException;
}