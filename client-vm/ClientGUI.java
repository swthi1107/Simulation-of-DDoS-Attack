import javax.swing.*;
import java.awt.*;

public class ClientGUI {
    private JTextArea logArea;
    private JLabel sentLabel;
    private JLabel successLabel;
    private JLabel statusLabel;
    private JComboBox<String> attackTypeBox;
    private JTextField ipField,portField,threadField,requestField;
    private FloodSimulator simulator = new FloodSimulator();

    public void createUI() {
        JFrame frame = new JFrame("Flood Simulator");
        frame.setSize(750,500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(1,3,20,0));
        sentLabel = createMetricLabel("Requests Sent: 0");
        successLabel = createMetricLabel("Successful: 0");
        statusLabel = createMetricLabel("Status: IDLE");
        statusLabel.setForeground(Color.GREEN);

        topPanel.add(sentLabel);
        topPanel.add(successLabel);
        topPanel.add(statusLabel);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(Color.BLACK);
        logArea.setForeground(Color.GREEN);

        JScrollPane scrollPane = new JScrollPane(logArea);

        attackTypeBox = new JComboBox<>(new String[]{"HTTP Flood","TCP Flood"});
        ipField = new JTextField(10);
        portField = new JTextField(5);
        threadField = new JTextField(5);
        requestField = new JTextField(6);

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("Type:")); inputPanel.add(attackTypeBox);
        inputPanel.add(new JLabel("IP:")); inputPanel.add(ipField);
        inputPanel.add(new JLabel("Port:")); inputPanel.add(portField);
        inputPanel.add(new JLabel("Threads:")); inputPanel.add(threadField);
        inputPanel.add(new JLabel("Requests:")); inputPanel.add(requestField);

        JButton startBtn = new JButton("Start Attack");
        JButton stopBtn = new JButton("Stop Attack");

        startBtn.addActionListener(e -> startFlood());
        stopBtn.addActionListener(e -> stopFlood());

        JPanel south = new JPanel(new BorderLayout());
        south.add(inputPanel,BorderLayout.NORTH);
        south.add(startBtn,BorderLayout.CENTER);
        south.add(stopBtn,BorderLayout.SOUTH);

        frame.add(topPanel,BorderLayout.NORTH);
        frame.add(scrollPane,BorderLayout.CENTER);
        frame.add(south,BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private void startFlood() {
        String ip = ipField.getText();
        int port = Integer.parseInt(portField.getText());
        int threads = Integer.parseInt(threadField.getText());
        int totalRequests = Integer.parseInt(requestField.getText());
        String target = "http://" + ip + ":" + port;

        statusLabel.setText("Status: ATTACKING");

        simulator.startFlood(target,threads,totalRequests,new FloodSimulator.FloodListener(){
            public void onUpdate(int sent,int success,String msg){
                sentLabel.setText("Requests Sent: "+sent);
                successLabel.setText("Successful: "+success);
                logArea.append(msg+"\n");
            }
            public void onComplete(){
                statusLabel.setText("Status: COMPLETED");
            }
        });
    }

    private void stopFlood() {
        simulator.stopFlood();
        statusLabel.setText("Status: STOPPED");
    }

    private JLabel createMetricLabel(String text){
        JLabel label = new JLabel(text,SwingConstants.CENTER);
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return label;
    }
}
