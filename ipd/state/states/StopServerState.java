//
package ipd.state.states;
import ipd.state.Server;

public class StopServerState extends AbstractServerState {
    public StopServerState(Server server) {
        super(server);
    }

    @Override
    public void handleMessage(String msg) {
        System.out.println("[StopServerState] Servidor detenido. Ignorando mensaje: " + msg);
    }
}