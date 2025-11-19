//
package ipd.state.states;

import ipd.state.Server;

public class StartingServerState extends AbstractServerState {
    private Thread starter;
    private volatile boolean cancelled = false;

    public StartingServerState(Server server) {
        super(server);
    }

    @Override
    public void enter() {
    cancelled = false;
        starter = new Thread(() -> {
            try {
                System.out.println("[StartingServerState] Iniciando... (esperando 10s)");
                int waited = 0;
                while (waited < 10 && !cancelled) {
                    Thread.sleep(1000);
                    waited++;
                    if (server.getRequestCount() >= server.getMaxRequest()) {
                        System.out.println("[StartingServerState] Detectado max request durante inicio -> Saturado");
                        server.setState(new SaturatedServerState(server));
                        return;
                    }
                }

                if (cancelled) return;
                server.setState(new StartServerState(server));
            } catch (InterruptedException e) {
                 Thread.currentThread().interrupt();
            }
        }, "Starter-Thread");
        starter.start();
    }

    @Override
    public void exit() {
        cancelled = true;
        if (starter != null) starter.interrupt();
    }

    @Override
    public void handleMessage(String msg) {
        boolean accepted = server.getMessageProcess().queueMessage(msg);
        if (accepted) {
            System.out.println("[StartingServerState] Mensaje en cola durante inicio: " + msg);
        } else {
            System.out.println("[StartingServerState] Mensaje rechazado (cola llena) durante inicio: " + msg);
        }
    }
}