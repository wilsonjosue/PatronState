//
package ipd.state.states;
import ipd.state.Server;

public class StartServerState extends AbstractServerState {
    public StartServerState(Server server) {
        super(server);
    }

    @Override
    public void enter() {
        System.out.println("[StartServerState] Servidor iniciado. Iniciando procesamiento de mensajes.");
        server.getMessageProcess().start();
    }

    @Override
    public void exit() {
        System.out.println("[StartServerState] Saliendo de estado Iniciado.");
        server.getMessageProcess().stop();
    }

    @Override
    public void handleMessage(String msg) {
        boolean accepted = server.getMessageProcess().queueMessage(msg);
        if (accepted) {
            System.out.println("[StartServerState] Mensaje aceptado para procesar: " + msg);
            if (server.getRequestCount() >= server.getMaxRequest()) {
                System.out.println("[StartServerState] Se alcanzó el máximo de peticiones -> Saturado");
                server.setState(new SaturatedServerState(server));
            }
        } else {
            System.out.println("[StartServerState] Mensaje rechazado (cola llena): " + msg);
        }
    }
}