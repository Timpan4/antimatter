package ee.vance.antimatter.boot;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** A login that waits for the background load runs the game's tasks, but none of the server's packets. */
class PacketHoldTest {
    private final ArrayDeque<Runnable> game = new ArrayDeque<>();
    private final List<String> ran = new ArrayList<>();
    private final PacketHold hold = new PacketHold(game::add);

    private void packet(String name) {
        game.add(hold.mark(() -> ran.add(name)));
    }

    private void runAll() {
        while (!game.isEmpty()) game.remove().run();
    }

    @Test
    void nestedWaitsRunBootTasksAndReplayPacketsInOrderAfterLogin() {
        packet("before");
        runAll();
        packet("p1");
        game.add(() -> ran.add("load"));
        packet("p2");
        hold.hold();
        hold.hold();
        runAll();
        assertEquals(List.of("before", "load"), ran);
        hold.release();
        packet("p3");
        runAll();
        assertEquals(List.of("before", "load"), ran);
        packet("p4"); // Already queued ahead of the drain.
        hold.release();
        assertEquals(List.of("before", "load"), ran);
        game.add(() -> ran.add("after"));
        runAll();
        assertEquals(List.of("before", "load", "p1", "p2", "p3", "p4", "after"), ran);
    }

    @Test
    void aWaitThatStartsInAKeptPacketKeepsTheRest() {
        hold.hold();
        game.add(hold.mark(() -> {
            ran.add("login");
            hold.hold();
            runAll();
            hold.release();
            ran.add("in");
        }));
        packet("p");
        runAll();
        hold.release();
        runAll();
        assertEquals(List.of("login", "in", "p"), ran);
    }

    @Test
    void aPacketThatThrowsDoesNotTakeTheOthersWithIt() {
        hold.hold();
        game.add(hold.mark(() -> {
            throw new IllegalStateException("bad packet");
        }));
        packet("p");
        runAll();
        hold.release();
        assertThrows(IllegalStateException.class, this::runAll);
        runAll();
        assertEquals(List.of("p"), ran);
    }

    @Test
    void theThreadsOfTheNetwork() {
        assertTrue(Deferred.ofNetwork("Netty Client IO #0"));
        assertTrue(Deferred.ofNetwork("Netty Epoll Client IO #3"));
        assertTrue(Deferred.ofNetwork("Netty Local Client IO #0"));
        assertFalse(Deferred.ofNetwork("Render thread"));
        assertFalse(Deferred.ofNetwork("Worker-Main-4"));
    }
}
