import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class MitigationManager {
    private static final int MAX_REQUESTS_PER_IP = 20;
    private static final int BLOCK_DURATION = 20000;

    private Map<String, AtomicInteger> requestCount = new ConcurrentHashMap<>();
    private Map<String, Long> blockedIPs = new ConcurrentHashMap<>();

    public boolean isBlocked(String ip) {
        if (blockedIPs.containsKey(ip)) {
            long blockedTime = blockedIPs.get(ip);
            if (System.currentTimeMillis() - blockedTime < BLOCK_DURATION) return true;
            else blockedIPs.remove(ip);
        }
        return false;
    }

    public void registerRequest(String ip) {
        requestCount.putIfAbsent(ip,new AtomicInteger(0));
        int count = requestCount.get(ip).incrementAndGet();
        if (count > MAX_REQUESTS_PER_IP) {
            blockedIPs.put(ip,System.currentTimeMillis());
            requestCount.remove(ip);
        }
    }

    public void sendBlockedResponse(HttpExchange exchange) throws IOException {
        String response = "429 - Too Many Requests (IP Temporarily Blocked)";
        exchange.sendResponseHeaders(429,response.length());
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
