
import rmi.*;
import javax.jms.*;
import org.apache.activemq.ActiveMQConnectionFactory;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;

public class MazeServer implements GameService, ChatService {

    private Map<Integer, Player> players = new HashMap<>();
    private int counter = 1;

    private String[] maze;

    private MessageProducer chatProducer;
    private Session chatSession;
    private Connection connection;

    public MazeServer() throws Exception {
        maze = MazeGenerator.getMaze();

        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");
        connection = factory.createConnection();
        connection.start();

        chatSession = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        Topic chatTopic = chatSession.createTopic("ChatTopic");
        chatProducer = chatSession.createProducer(chatTopic);

        new UdpMovementHandler(players, maze, 5000).start();
    }

    public void closeResources() {
        try {
            if (chatProducer != null) chatProducer.close();
            if (chatSession != null) chatSession.close();
            if (connection != null) connection.close();
        } catch (JMSException e) {
            System.err.println("Erreur lors de la fermeture des ressources JMS : " + e.getMessage());
        }
    }

    @Override
    public synchronized int connect(String playerName, ChatClientCallback cb) {
        int id = counter++;

        players.put(id, new Player(id, playerName, 1, 1));

        broadcast("SERVER", playerName + " a rejoint le jeu.");

        return id;
    }

    @Override
    public void disconnect(int playerId) {
        Player p = players.remove(playerId);
        if (p != null) {
            broadcast("SERVER", p.name + " s'est déconnecté.");
        }
    }

    @Override
    public String[] getMaze() {
        return maze;
    }

    @Override
    public void sendMessage(int playerId, String message) {
        Player p = players.get(playerId);
        broadcast(p.name, message);
    }

    private void broadcast(String from, String msg) {
        try {
            TextMessage m = chatSession.createTextMessage(from + ": " + msg); 
            chatProducer.send(m);
        } catch (JMSException e) {
            System.err.println("Erreur JMS lors de l'envoi du message : " + e.getMessage());
            e.printStackTrace(); 
        }
    }

    public static void main(String[] args) throws Exception {

        MazeServer server = new MazeServer();

        try {
            GameService gameStub = (GameService) UnicastRemoteObject.exportObject(server, 0);
            ChatService chatStub = (ChatService) UnicastRemoteObject.exportObject(server, 0);

            Registry reg = LocateRegistry.createRegistry(1099);
            reg.rebind("GameService", gameStub);
            reg.rebind("ChatService", chatStub);

            System.out.println("Serveur lancé ! (RMI et JMS/ActiveMQ)");
        } catch (Exception e) {
            System.err.println("Erreur lors du lancement du serveur : " + e.toString());
            e.printStackTrace();
        }
    }
}