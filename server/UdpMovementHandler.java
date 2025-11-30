
import java.net.*;
import java.util.Map;

public class UdpMovementHandler extends Thread {

    private DatagramSocket socket;
    private Map<Integer, Player> players;
    private String[] maze;

    public UdpMovementHandler(Map<Integer, Player> players, String[] maze, int port) throws Exception {
        this.players = players;
        this.maze = maze;
        this.socket = new DatagramSocket(port);
        System.out.println("[UDP] Running on port " + port);
    }

    @Override
    public void run() {
        try {
            byte[] buffer = new byte[256];
            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String data = new String(packet.getData(), 0, packet.getLength());
                String[] parts = data.split(";");

                int id = Integer.parseInt(parts[1]);
                String dir = parts[2];

                Player p = players.get(id);

                int nx = p.x;
                int ny = p.y;

                if (dir.equals("UP")) ny--;
                if (dir.equals("DOWN")) ny++;
                if (dir.equals("LEFT")) nx--;
                if (dir.equals("RIGHT")) nx++;

                // vérifier collision
                if (maze[ny].charAt(nx) != '#') {
                    p.x = nx;
                    p.y = ny;
                }

                // renvoyer update
                String response = "UPDATE;" + id + ";" + p.x + ";" + p.y;

                byte[] out = response.getBytes();
                DatagramPacket reply =
                        new DatagramPacket(out, out.length, packet.getAddress(), packet.getPort());

                socket.send(reply);

                // test victoire
                if (maze[p.y].charAt(p.x) == 'E') {
                    String win = "WIN;" + p.name;
                    DatagramPacket winPacket =
                            new DatagramPacket(win.getBytes(), win.length(), packet.getAddress(), packet.getPort());
                    socket.send(winPacket);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
