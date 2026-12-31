package ee.vance.antimatter.boot;

import java.util.ArrayDeque;
import java.util.function.Consumer;

/** Only the game thread touches the queue. Netty wraps tasks before handing them over. */
final class PacketHold {
    private final ArrayDeque<Runnable> kept = new ArrayDeque<>();
    /** Puts a task at the end of the game's queue. Never runs it at once. */
    private final Consumer<Runnable> queue;
    private volatile int holding;

    PacketHold(Consumer<Runnable> queue) {
        this.queue = queue;
    }

    boolean holding() {
        return holding > 0;
    }

    Runnable mark(Runnable packet) {
        return () -> {
            if (!holding() && kept.isEmpty()) {
                packet.run();
                return;
            }
            kept.add(packet);
            if (!holding()) drain();
        };
    }

    void hold() {
        holding++;
    }

    void release() {
        // Publish the queued drain before Netty can submit unwrapped tasks.
        if (holding == 1 && !kept.isEmpty()) queue.accept(this::drain);
        holding--;
    }

    private void drain() {
        try {
            Runnable packet;
            while (holding == 0 && (packet = kept.poll()) != null) {
                packet.run();
            }
        } finally {
            // One that throws must not take the others with it. While holding, release() sees to them.
            if (holding == 0 && !kept.isEmpty()) {
                queue.accept(this::drain);
            }
        }
    }
}
