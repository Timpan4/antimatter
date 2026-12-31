package ee.vance.antimatter.boot;

import java.util.ArrayDeque;
import java.util.function.Consumer;

/**
 * Keeps packets back while the game thread waits inside a login. The wait has to run the game's tasks, because the background load
 * finishes through them, but a packet of the play phase that runs before there is a player ends the connection.
 *
 * <p>Tasks are marked where the network's threads hand them over. A marked one that comes up during the wait is put aside, and all of
 * them run in their old order, before any later one, once the login is over. Everything except {@link #mark} belongs to the game thread.
 */
final class PacketHold {
    private final ArrayDeque<Runnable> kept = new ArrayDeque<>();
    /** Puts a task at the end of the game's queue. Never runs it at once. */
    private final Consumer<Runnable> queue;
    private int holding;

    PacketHold(Consumer<Runnable> queue) {
        this.queue = queue;
    }

    /** Any thread. */
    Runnable mark(Runnable packet) {
        return () -> {
            if (holding > 0) {
                kept.add(packet);
            } else if (kept.isEmpty()) {
                packet.run();
            } else {
                kept.add(packet);
                drain();
            }
        };
    }

    void hold() {
        holding++;
    }

    void release() {
        // Not now: the login that waited is still running.
        if (--holding == 0 && !kept.isEmpty()) {
            queue.accept(this::drain);
        }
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
