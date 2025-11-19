package ipd.state;

import ipd.state.states.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Server {
    public static final int MAX_REQUEST = 5;

    private final MessageProcess messageProcess;
    private AbstractServerState state;
    private final AtomicInteger requestCount = new AtomicInteger(0);

    public Server() {
        this.messageProcess = new MessageProcess(this);
        setState(new StopServerState(this));
    }

    public synchronized void setState(AbstractServerState newState) {
        if (newState instanceof StopServerState && state instanceof StartingServerState) {
            System.out.println("[Server] No se puede apagar mientras se encuentra en Iniciando.");
            return;
        }

        if (state != null) {
            state.exit();
        }

        this.state = newState;
        System.out.println("[Server] Estado cambiado a: " + newState.getName());
        state.enter();
    }

    public AbstractServerState getState() {
        return state;
    }

    public void handleMessage(String msg) {
        state.handleMessage(msg);
    }

    public MessageProcess getMessageProcess() {
        return messageProcess;
    }

    public void incRequest() {
        int n = requestCount.incrementAndGet();
        System.out.println("[Server] Requests en cola: " + n);
    }

    public void decRequest() {
        int n = requestCount.decrementAndGet();
        if (n < 0) requestCount.set(0);
        System.out.println("[Server] Requests en cola: " + requestCount.get());
    }

    public int getRequestCount() {
        return requestCount.get();
    }

    public int getMaxRequest() {
        return MAX_REQUEST;
    }
}