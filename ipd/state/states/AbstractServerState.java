package ipd.state.states;
import ipd.state.Server;

public abstract class AbstractServerState {
    protected final Server server;

    public AbstractServerState(Server server) {
        this.server = server;
    }

    public void enter() {}

    public void exit() {}

    public abstract void handleMessage(String msg);

    public String getName() {
        return this.getClass().getSimpleName();
    }
}