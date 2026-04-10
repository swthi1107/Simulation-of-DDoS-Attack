import javax.swing.*;
public class ServerMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            while (true) {
                String input = JOptionPane.showInputDialog(null,"Enter Port Number:","Start DDoS Monitoring Server",JOptionPane.QUESTION_MESSAGE);
                if (input == null) System.exit(0);
                try {
                    int port = Integer.parseInt(input);
                    if (port < 1024 || port > 65535) throw new NumberFormatException();
                    ServerGUI gui = new ServerGUI(port);
                    gui.createUI();
                    break;
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null,"Invalid Port Number!\nPlease enter between 1024 and 65535.","Error",JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
