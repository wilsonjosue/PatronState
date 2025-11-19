//
package ipd.state.states;

import ipd.state.Server;

public class SaturatedServerState extends AbstractServerState {
    private Thread monitor;
    private volatile boolean running = true;

    public SaturatedServerState(Server server) {
        super(server);
    }

    @Override
    public void enter() {
        System.out.println("[SaturatedServerState] Servidor en estado Saturado. Rechazando nuevas peticiones.");
        running = true;
        monitor = new Thread(() -> {
            try {
                while (running) {
                    Thread.sleep(1000);
                    if (server.getRequestCount() <= 4) {
                        System.out.println("[SaturatedServerState] Carga reducida -> Volver a Iniciado");
                        server.setState(new StartServerState(server));
                        return;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Saturation-Monitor");
        monitor.start();
    }

    @Override
    public void exit() {
        running = false;
        if (monitor != null) monitor.interrupt();
    }

    @Override
    public void handleMessage(String msg) {
        System.out.println("[SaturatedServerState] Servidor saturado. Rechazando mensaje: " + msg);
    }
}