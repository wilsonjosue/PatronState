//
package ipd.state;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class MessageProcess {
    private final Server server;
    private final BlockingQueue<String> queue;
    private volatile boolean running = false;
    private Thread worker;

    public MessageProcess(Server server) {
        this.server = server;
        this.queue = new LinkedBlockingQueue<>(server.getMaxRequest());
    }

    public boolean queueMessage(String msg) {
        boolean accepted = queue.offer(msg);
        if (accepted) {
            server.incRequest();
            System.out.println("[MessageProcess] Mensaje encolado: " + msg);
        } else {
            System.out.println("[MessageProcess] Cola llena. Mensaje rechazado: " + msg);
        }
        return accepted;
    }

    public synchronized void start() {
        if (running) return;
        running = true;
        worker = new Thread(() -> {
        System.out.println("[MessageProcess] Inicia procesamiento de mensajes (1 por 10s)");
        while (running) {
            try {
                String msg = queue.take();
                System.out.println("[MessageProcess] Procesando mensaje: " + msg);
                Thread.sleep(10_000);
                server.decRequest();
                System.out.println("[MessageProcess] Mensaje procesado: " + msg);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[MessageProcess] Hilo de procesamiento finalizado");
        }, "MessageProcess-Worker");
        worker.start();
    }

    public synchronized void stop() {
        running = false;
        if (worker != null) worker.interrupt();
            System.out.println("[MessageProcess] Detenido");
    }
}