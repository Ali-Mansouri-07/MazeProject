

import rmi.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class MazeClient {

    public static void main(String[] args) throws Exception {

        String name = "Player" + (int)(Math.random()*100);

        Registry reg = LocateRegistry.getRegistry("localhost", 1099);

        GameService game = (GameService) reg.lookup("GameService");
        ChatService chat = (ChatService) reg.lookup("ChatService");

        // GUI
        MazeGUI gui = new MazeGUI(name);

        // Connexion
        int id = game.connect(name, null);
        gui.appendChat("[SYSTEM] Connecté en tant que " + name);

        // Labyrinthe
        String[] maze = game.getMaze();
        gui.displayMaze(maze);

        // UDP client
        UdpClient udp = new UdpClient();

        gui.setOnMoveUp(() -> { try { udp.sendMove(id,"UP"); } catch(Exception ignored){} });
        gui.setOnMoveDown(() -> { try { udp.sendMove(id,"DOWN"); } catch(Exception ignored){} });
        gui.setOnMoveLeft(() -> { try { udp.sendMove(id,"LEFT"); } catch(Exception ignored){} });
        gui.setOnMoveRight(() -> { try { udp.sendMove(id,"RIGHT"); } catch(Exception ignored){} });

        gui.setChatSender(msg -> {
            try { chat.sendMessage(id,msg); }
            catch(Exception ignored){}
        });

        // JMS listener
        new JmsChatListener(gui).start();
    }
}
