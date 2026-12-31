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

    private void task(String name) {
        game.add(() -> ran.add(name));
    }

    private void runAll() {
        for (Runnable r; (r = game.poll()) != null; ) {
            r.run();
        }
    }

    @Test
    void withoutAWaitNothingChanges() {
        packet("a");
        task("b");
        packet("c");
        runAll();
        assertEquals(List.of("a", "b", "c"), ran);
    }

    @Test
    void tasksRunDuringTheWaitAndPacketsAfterItInOrder() {
        packet("p1");
        task("load");
        packet("p2");
        hold.hold();
        runAll();
        assertEquals(List.of("load"), ran);
        packet("p3"); // came in while waiting, still in the queue
        hold.release();
        assertEquals(List.of("load"), ran, "the login itself is not over yet");
        packet("p4");
        runAll();
        assertEquals(List.of("load", "p1", "p2", "p3", "p4"), ran);
    }

    @Test
    void aWaitWithinAWaitDoesNotEndTheOuterOne() {
        hold.hold();
        packet("p");
        hold.hold();
        runAll();
        hold.release();
        runAll();
        assertEquals(List.of(), ran);
        hold.release();
        runAll();
        assertEquals(List.of("p"), ran);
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
