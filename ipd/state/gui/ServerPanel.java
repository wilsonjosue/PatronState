//ServerPanel.java
package ipd.state.gui;
// Paquete: ipd.state.gui
// Archivo: ServerPanel.java
import ipd.state.Server;
import ipd.state.states.StopServerState;
import ipd.state.states.StartingServerState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Panel principal de la UI para controlar y monitorear el Server.
 * - Muestra estado actual
 * - Muestra número de requests en cola
 * - Permite iniciar/detener y enviar mensajes
 * - Redirige System.out/System.err al área de texto de logs
 */
public class ServerPanel extends JFrame {
    private final Server server;

    private final JTextArea logArea = new JTextArea(18, 70);
    private final JLabel stateLabel = new JLabel("Estado: -");
    private final JLabel reqCountLabel = new JLabel("Requests en cola: 0");

    private final JButton startButton = new JButton("Iniciar / Detener");
    private final JButton sendButton = new JButton("Enviar petición");
    private final JButton clearLogButton = new JButton("Limpiar log");

    private final JTextField messageField = new JTextField(30);

    private final Timer uiTimer; // para refrescar estado en la UI

    public ServerPanel(Server server) {
        super("Servidor - Demo (Patrón State) - GUI Completo");
        this.server = server;
        initComponents();

        // Timer Swing para refrescar labels cada 500ms
        uiTimer = new Timer(500, (ActionEvent e) -> updateStatus());
        uiTimer.start();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // Top panel: controles
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topPanel.add(startButton);
        topPanel.add(new JLabel("Mensaje:"));
        topPanel.add(messageField);
        topPanel.add(sendButton);
        topPanel.add(clearLogButton);

        add(topPanel, BorderLayout.NORTH);

        // Center: log area
        logArea.setEditable(false);
        JScrollPane scroll = new JScrollPane(logArea);
        add(scroll, BorderLayout.CENTER);

        // Bottom: estado y contadores
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        bottom.add(stateLabel);
        bottom.add(reqCountLabel);
        add(bottom, BorderLayout.SOUTH);

        // Conectar salida de consola
        ConsoleAppender.attach(logArea);

        // Listeners
        startButton.addActionListener((ActionEvent e) -> startAction());
        sendButton.addActionListener((ActionEvent e) -> sendMessageEvent());
        clearLogButton.addActionListener((ActionEvent e) -> logArea.setText(""));

        // Permitir ENTER en el campo de mensaje para enviar
        messageField.addActionListener((ActionEvent e) -> sendMessageEvent());

        pack();
        setLocationRelativeTo(null);
    }

    private void startAction() {
        // Si está detenido -> iniciar (poner Iniciando), si no -> intentar detener
        if (server.getState() instanceof StopServerState) {
            server.setState(new StartingServerState(server));
        } else {
            server.setState(new StopServerState(server));
        }
    }

    private void sendMessageEvent() {
        String msg = messageField.getText().trim();
        if (msg.isEmpty()) {
            // generar un id automático si no hay texto
            msg = "UserMessage-" + System.currentTimeMillis();
        }

        server.handleMessage(msg);
        messageField.setText("");
    }

    private void updateStatus() {
        // Leer estado y contador del servidor y actualizar la UI
        String stateName = server.getState() != null ? server.getState().getName() : "-";
        stateLabel.setText("Estado: " + stateName);
        reqCountLabel.setText("Requests en cola: " + server.getRequestCount());

        // Cambiar color de etiqueta de estado según el estado (visual)
        switch (stateName) {
            case "StopServerState":
                stateLabel.setForeground(Color.RED);
                break;
            case "StartingServerState":
                stateLabel.setForeground(new Color(255, 140, 0)); // naranja
                break;
            case "StartServerState":
                stateLabel.setForeground(new Color(0, 128, 0)); // verde
                break;
            case "SaturatedServerState":
                stateLabel.setForeground(Color.MAGENTA);
                break;
            default:
                stateLabel.setForeground(Color.BLACK);
        }
    }

    public void stopPanel() {
        if (uiTimer != null) uiTimer.stop();
        ConsoleAppender.detach();
    }

    /**
     * Lanzador estático para mostrar la GUI
     */
    public static void showGui() {
        SwingUtilities.invokeLater(() -> {
            Server srv = new Server();
            ServerPanel panel = new ServerPanel(srv);
            panel.setVisible(true);
        });
    }
}

