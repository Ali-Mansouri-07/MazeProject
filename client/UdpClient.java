

import java.net.*;

public class UdpClient {

    private DatagramSocket socket;
    private InetAddress address;

    public UdpClient() throws Exception {
        socket = new DatagramSocket();
        address = InetAddress.getByName("localhost");
    }

    public void sendMove(int playerId, String dir) throws Exception {
        String msg = "MOVE;" + playerId + ";" + dir;
        byte[] buffer = msg.getBytes();

        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, address, 5000);
        socket.send(packet);

        // recevoir réponse
        byte[] buf = new byte[256];
        DatagramPacket reply = new DatagramPacket(buf, buf.length);
        socket.receive(reply);

        System.out.println("Server says: " + new String(reply.getData(), 0, reply.getLength()));
    }
}
