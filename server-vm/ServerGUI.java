import javax.swing.*;
import java.awt.*;
public class ServerGUI {
    private int port;
    private SimpleHttpServer server;
    private JTextArea logArea;
    private JLabel requestLabel;
    private JLabel rpsLabel;
    private JLabel statusLabel;

    public ServerGUI(int port) { this.port = port; }

    public void createUI() {
        JFrame frame = new JFrame("DDoS Monitoring Dashboard - Port " + port);
        frame.setSize(750, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(1,3,20,0));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        requestLabel = createMetricLabel("Total Requests: 0");
        rpsLabel = createMetricLabel("Requests/sec: 0");
        statusLabel = createMetricLabel("Status: NORMAL");
        statusLabel.setForeground(Color.GREEN);

        topPanel.add(requestLabel);
        topPanel.add(rpsLabel);
        topPanel.add(statusLabel);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced",Font.PLAIN,13));
        logArea.setBackground(Color.BLACK);
        logArea.setForeground(Color.GREEN);

        JScrollPane scrollPane = new JScrollPane(logArea);

        JPanel buttonPanel = new JPanel();
        JButton startBtn = new JButton("Start Server");
        JButton stopBtn = new JButton("Stop Server");
        JButton mitigateBtn = new JButton("Enable Mitigation");

        styleButton(startBtn);
        styleButton(stopBtn);
        styleButton(mitigateBtn);

        buttonPanel.add(startBtn);
        buttonPanel.add(stopBtn);
        buttonPanel.add(mitigateBtn);

        startBtn.addActionListener(e -> startServer());
        stopBtn.addActionListener(e -> stopServer());
        mitigateBtn.addActionListener(e -> toggleMitigation(mitigateBtn));

        frame.add(topPanel,BorderLayout.NORTH);
        frame.add(scrollPane,BorderLayout.CENTER);
        frame.add(buttonPanel,BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private JLabel createMetricLabel(String text) {
        JLabel label = new JLabel(text,SwingConstants.CENTER);
        label.setFont(new Font("Arial",Font.BOLD,18));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return label;
    }

    private void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setBackground(new Color(30,144,255));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial",Font.BOLD,18));
    }

    private void toggleMitigation(JButton button) {
        if (server == null) return;
        if (button.getText().equals("Enable Mitigation")) {
            server.enableMitigation(true);
            button.setText("Disable Mitigation");
            logArea.append("Mitigation Enabled\n");
        } else {
            server.enableMitigation(false);
            button.setText("Enable Mitigation");
            logArea.append("Mitigation Disabled\n");
        }
    }

    private void startServer() {
        server = new SimpleHttpServer(port,logArea,requestLabel,rpsLabel,statusLabel);
        server.start();
    }

    private void stopServer() {
        if (server != null) {
            server.stop();
            logArea.append("Server stopped\n");
        }
    }
}
