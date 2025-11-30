

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MazeGUI extends JFrame {

    // Zones d’affichage
    private JTextArea mazeArea;
    private JTextArea chatArea;
    private JTextField chatInput;

    // Boutons
    private JButton sendButton;

    // Callbacks (fournis par ton client)
    private Runnable onMoveUp;
    private Runnable onMoveDown;
    private Runnable onMoveLeft;
    private Runnable onMoveRight;
    private ChatSender chatSender;

    // Interface fonctionnelle pour envoyer un message
    @FunctionalInterface
    public interface ChatSender {
        void sendChat(String msg);
    }

    // ====================
    //     CONSTRUCTEUR
    // ====================
    public MazeGUI(String playerName) {
        super("Labyrinthe Multijoueur - " + playerName);

        // Layout principal
        setLayout(new BorderLayout());

        // ----- Zone labyrinthe -----
        mazeArea = new JTextArea(20, 30);
        mazeArea.setEditable(false);
        mazeArea.setFont(new Font("Monospaced", Font.PLAIN, 16));
        mazeArea.setBackground(Color.BLACK);
        mazeArea.setForeground(Color.GREEN);

        add(new JScrollPane(mazeArea), BorderLayout.CENTER);

        // ----- Panneau chat -----
        JPanel chatPanel = new JPanel(new BorderLayout());

        chatArea = new JTextArea(10, 25);
        chatArea.setEditable(false);
        chatArea.setFont(new Font("SansSerif", Font.PLAIN, 13));

        chatPanel.add(new JScrollPane(chatArea), BorderLayout.CENTER);

        chatInput = new JTextField();
        sendButton = new JButton("Envoyer");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(chatInput, BorderLayout.CENTER);
        bottom.add(sendButton, BorderLayout.EAST);

        chatPanel.add(bottom, BorderLayout.SOUTH);

        add(chatPanel, BorderLayout.EAST);

        // ----- Gestion des touches -----
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {

                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP:
                        if (onMoveUp != null) onMoveUp.run();
                        break;
                    case KeyEvent.VK_DOWN:
                        if (onMoveDown != null) onMoveDown.run();
                        break;
                    case KeyEvent.VK_LEFT:
                        if (onMoveLeft != null) onMoveLeft.run();
                        break;
                    case KeyEvent.VK_RIGHT:
                        if (onMoveRight != null) onMoveRight.run();
                        break;
                }
            }
        });

        // ----- Envoi chat -----
        sendButton.addActionListener(e -> sendChatMessage());
        chatInput.addActionListener(e -> sendChatMessage());

        // Fenêtre
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);

        // Focus sur fenêtre pour utiliser les flèches
        this.requestFocusInWindow();
    }

    // ============================
    // Méthodes utilitaires
    // ============================

    private void sendChatMessage() {
        String msg = chatInput.getText().trim();
        if (!msg.isEmpty()) {
            if (chatSender != null) chatSender.sendChat(msg);
            chatInput.setText("");
        }
    }

    // ----------------------------
    //     MISE À JOUR IHM
    // ----------------------------

    /** Affiche le labyrinthe dans la zone dédiée */
    public void displayMaze(String[] maze) {
        mazeArea.setText("");
        for (String line : maze) {
            mazeArea.append(line + "\n");
        }
    }

    /** Ajoute une ligne dans le chat */
    public void appendChat(String message) {
        chatArea.append(message + "\n");
    }

    /** Met à jour la position d'un joueur */
    public void updatePosition(int x, int y) {
        mazeArea.append("→ Nouvelle position : (" + x + ", " + y + ")\n");
    }

    // ----------------------------
    //  Callbacks à connecter
    // ----------------------------

    public void setOnMoveUp(Runnable r) { this.onMoveUp = r; }
    public void setOnMoveDown(Runnable r) { this.onMoveDown = r; }
    public void setOnMoveLeft(Runnable r) { this.onMoveLeft = r; }
    public void setOnMoveRight(Runnable r) { this.onMoveRight = r; }

    public void setChatSender(ChatSender sender) { this.chatSender = sender; }
}
