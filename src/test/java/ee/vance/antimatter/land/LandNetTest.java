package ee.vance.antimatter.land;

import ee.vance.antimatter.land.LandNet.Payload;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/** The land's packets between LandServer and NeoForge, without a game. */
class LandNetTest {
    private final List<byte[]> sent = new ArrayList<>();
    private boolean channel = true, broken;

    @AfterEach
    void disconnect() {
        LandNet.connection(null);
        LandServer.tick(null, false);
    }

    private ICommonPacketListener listener(boolean local) {
        Connection connection = new Connection(PacketFlow.CLIENTBOUND) {
            @Override
            public boolean isMemoryConnection() {
                return local;
            }
        };
        return (ICommonPacketListener) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{ICommonPacketListener.class}, (self, method, args) -> switch (method.getName()) {
            case "getConnection" -> connection;
            case "hasChannel" -> channel && args[0] == Payload.TYPE;
            case "send" -> {
                if (broken) throw new UnsupportedOperationException("may not be sent");
                sent.add(((Payload) args[0]).data());
                yield null;
            }
            default -> throw new AssertionError(method);
        });
    }

    @Test
    void theBytesAloneAreOnTheWire() {
        assertEquals("antimatter:land", Payload.TYPE.id().toString());
        for (byte[] data : new byte[][]{{}, {1, 2}, {-1, 0, 127, -128}, new byte[70_000]}) {
            var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY, ConnectionType.NEOFORGE);
            try {
                buf.writeByte(9);
                Payload.CODEC.encode(buf, new Payload(data));
                buf.readByte();
                assertEquals(data.length, buf.readableBytes());
                byte[] wire = new byte[data.length];
                buf.getBytes(buf.readerIndex(), wire);
                assertArrayEquals(data, wire);
                assertArrayEquals(data, Payload.CODEC.decode(buf).data());
                assertEquals(0, buf.readableBytes());
            } finally {
                buf.release();
            }
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void theChannelIsOptionalAndATakenOneIsLeftAlone() throws ReflectiveOperationException {
        var field = NetworkRegistry.class.getDeclaredField("PAYLOAD_REGISTRATIONS");
        field.setAccessible(true);
        var play = ((Map<ConnectionProtocol, Map<?, PayloadRegistration<?>>>) field.get(null)).get(ConnectionProtocol.PLAY);
        assertFalse(play.containsKey(Payload.TYPE.id()));
        try {
            assertTrue(LandNet.register(new RegisterPayloadHandlersEvent()));
            PayloadRegistration<?> made = play.get(Payload.TYPE.id());
            assertEquals("2", made.version());
            assertTrue(made.optional());
            assertEquals(Optional.empty(), made.flow());
            assertFalse(LandNet.register(new RegisterPayloadHandlersEvent()));
            assertSame(made, play.get(Payload.TYPE.id()));
        } finally {
            play.remove(Payload.TYPE.id());
        }
    }

    @Test
    void onlyTheCurrentRemoteServerCanExchangeLand() {
        var remote = listener(false);
        byte[] request = {1, 2};
        assertFalse(LandNet.send(request));
        LandNet.connection(listener(true));
        assertFalse(LandNet.send(request));
        channel = false;
        LandNet.connection(remote);
        assertFalse(LandNet.send(request));
        channel = true;
        LandNet.connection(remote);
        LandServer.tick(remote, true);
        assertArrayEquals(request, sent.getFirst());
        assertTrue(CompletableFuture.supplyAsync(() -> LandNet.send(request)).join());
        assertArrayEquals(request, sent.getLast());
        byte[] hello = LandServerTest.hello(42, "minecraft:overworld");
        LandNet.received(listener(false), hello);
        assertFalse(LandServer.has("minecraft:overworld"));
        LandNet.received(remote, hello);
        assertTrue(LandServer.has("minecraft:overworld"));
        channel = false;
        assertFalse(LandNet.send(request));
        channel = true;
        broken = true;
        assertFalse(LandNet.send(request));
        broken = false;
        LandNet.connection(null);
        assertFalse(LandNet.send(request));
        assertEquals(2, sent.size());
    }
}
