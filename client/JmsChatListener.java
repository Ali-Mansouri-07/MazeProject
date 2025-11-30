
import javax.jms.*;
import org.apache.activemq.ActiveMQConnectionFactory;

public class JmsChatListener extends Thread {

    private MazeGUI gui;

    public JmsChatListener(MazeGUI gui) {
        this.gui = gui;
    }

    @Override
    public void run() {
        try {
            ConnectionFactory f = new ActiveMQConnectionFactory("tcp://localhost:61616");
            Connection c = f.createConnection();
            c.start();

            Session s = c.createSession(false, Session.AUTO_ACKNOWLEDGE);

            Topic chatTopic = s.createTopic("ChatTopic");
            MessageConsumer cons = s.createConsumer(chatTopic);

            cons.setMessageListener(m -> {
                try {
                    String txt = ((TextMessage)m).getText();
                    gui.appendChat(txt);
                } catch(Exception e) {}
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
