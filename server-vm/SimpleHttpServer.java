import com.sun.net.httpserver.*;
import javax.swing.*;
import java.awt.Font;
import java.io.*;
import java.net.InetSocketAddress;
import java.time.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class SimpleHttpServer {
    private HttpServer server;
    private JTextArea logArea;
    private JLabel requestLabel;
    private JLabel rpsLabel;
    private JLabel statusLabel;

    private AtomicInteger totalRequests = new AtomicInteger(0);
    private AtomicInteger requestsThisSecond = new AtomicInteger(0);
    private AtomicInteger blockedThisSecond = new AtomicInteger(0);

    private int port;
    private static final int ALERT_THRESHOLD = 20;

    private boolean mitigationEnabled = false;
    private MitigationManager mitigation = new MitigationManager();

    public SimpleHttpServer(int port,JTextArea logArea,JLabel requestLabel,JLabel rpsLabel,JLabel statusLabel) {
        this.port = port;
        this.logArea = logArea;
        this.requestLabel = requestLabel;
        this.rpsLabel = rpsLabel;
        this.statusLabel = statusLabel;
        this.logArea.setFont(new Font("Monospaced",Font.PLAIN,16));
        startMonitoring();
    }

    public void enableMitigation(boolean enable) { this.mitigationEnabled = enable; }

    private synchronized void logToFile(String message) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("server_log.txt",true))) {
            writer.write(message);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Log write failed");
        }
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(port),0);
            server.createContext("/",new MyHandler());
            server.setExecutor(Executors.newFixedThreadPool(50));
            server.start();
            logArea.append("Server started at port " + port + "\n");
            logToFile("SERVER STARTED on port " + port);
        } catch (IOException e) {
            logArea.append("Failed to start server\n");
        }
    }

    public void stop() {
        logToFile("SERVER STOPPED");
        if (server != null) server.stop(0);
    }

    private void startMonitoring() {
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    int rps = requestsThisSecond.getAndSet(0);
                    int blocked = blockedThisSecond.getAndSet(0);

                    SwingUtilities.invokeLater(() -> {
                        rpsLabel.setText("Requests/sec: " + rps);
                        if (mitigationEnabled) {
                            if (blocked > 0) {
                                statusLabel.setText("Status: MITIGATING ATTACK");
                                statusLabel.setForeground(java.awt.Color.ORANGE);
                            } else {
                                statusLabel.setText("Status: PROTECTED");
                                statusLabel.setForeground(java.awt.Color.GREEN);
                            }
                        } else {
                            if (rps > ALERT_THRESHOLD) {
                                statusLabel.setText("Status: UNDER ATTACK");
                                statusLabel.setForeground(java.awt.Color.RED);
                            } else {
                                statusLabel.setText("Status: NORMAL");
                                statusLabel.setForeground(java.awt.Color.GREEN);
                            }
                        }
                    });
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    class MyHandler implements HttpHandler {
        public void handle(HttpExchange exchange) throws IOException {
            long startTime = System.currentTimeMillis();
            String ip = exchange.getRemoteAddress().getAddress().getHostAddress();
            LocalDate date = LocalDate.now();
            LocalTime time = LocalTime.now().withNano(0);

            if (mitigationEnabled) {
                if (mitigation.isBlocked(ip)) {
                    mitigation.sendBlockedResponse(exchange);
                    blockedThisSecond.incrementAndGet();
                    logToFile(date+" "+time+" | IP: "+ip+" | BLOCKED");
                    return;
                }
                mitigation.registerRequest(ip);
            }

            totalRequests.incrementAndGet();
            requestsThisSecond.incrementAndGet();

            String htmlResponse = "<html><body><h1>Java HTTP Server</h1><p>Date: "+date+"</p><p>Time: "+time+"</p><p>Status: Running</p></body></html>";

            exchange.getResponseHeaders().add("Content-Type","text/html");
            exchange.sendResponseHeaders(200,htmlResponse.getBytes().length);

            OutputStream os = exchange.getResponseBody();
            os.write(htmlResponse.getBytes());
            os.close();

            long endTime = System.currentTimeMillis();
            int total = totalRequests.get();

            logToFile(date+" "+time+" | IP: "+ip+" | ResponseTime: "+(endTime-startTime)+" ms");

            SwingUtilities.invokeLater(() -> {
                requestLabel.setText("Total Requests: " + total);
                logArea.append("Request from: "+ip+" | Time: "+(endTime-startTime)+" ms\n");
            });
        }
    }
}
