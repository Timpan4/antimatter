package ee.vance.antimatter.land;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/** The land's packets between LandServer and NeoForge, without a game. */
class LandNetTest {
    private final List<byte[]> sent = new ArrayList<>();
    private boolean channel = true, gone, broken;
    private Supplier<ICommonPacketListener> before;

    @BeforeEach
    void connect() {
        before = LandNet.connection;
        LandNet.connection = () -> gone ? null : listener();
        LandServer.tick(null, false);
    }

    @AfterEach
    void disconnect() {
        LandNet.logout();
        LandNet.connection = before;
        LandServer.tick(new Object(), false);
        LandServer.tick(null, false);
    }

    private ICommonPacketListener listener() {
        Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        return (ICommonPacketListener) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{ICommonPacketListener.class}, (self, method, args) -> switch (method.getName()) {
            case "getConnection" -> connection;
            case "hasChannel" -> channel && args[0] == LandPayload.TYPE;
            case "send" -> {
                if (broken) throw new UnsupportedOperationException("may not be sent");
                sent.add(((LandPayload) args[0]).data());
                yield null;
            }
            default -> throw new AssertionError(method);
        });
    }

    private static RegistryFriendlyByteBuf buffer(byte... raw) {
        return new RegistryFriendlyByteBuf(Unpooled.buffer().writeBytes(raw), RegistryAccess.EMPTY, ConnectionType.NEOFORGE);
    }

    private static boolean offered() throws ReflectiveOperationException {
        var f = LandServer.class.getDeclaredField("offered");
        f.setAccessible(true);
        return f.getBoolean(null);
    }

    private static byte[] hello() {
        byte[] name = "minecraft:overworld".getBytes(StandardCharsets.UTF_8);
        ByteBuffer b = ByteBuffer.allocate(64).put((byte) 1).put((byte) 2).putLong(4242).put((byte) 64).put((byte) 1)
                .put((byte) name.length).put(name).put((byte) 127).put((byte) 126);
        return Arrays.copyOf(b.array(), b.position());
    }

    @Test
    void theBytesAloneAreOnTheWire() {
        assertEquals("antimatter:land", LandPayload.TYPE.id().toString());
        byte[] large = new byte[70_000];
        for (int i = 0; i < large.length; i++) large[i] = (byte) (i * 31);
        for (byte[] data : new byte[][]{{}, {1, 2}, {3}, {-1, 0, 127, -128}, large}) {
            RegistryFriendlyByteBuf buf = buffer();
            LandPayload.STREAM_CODEC.encode(buf, new LandPayload(data));
            byte[] wire = new byte[buf.readableBytes()];
            buf.getBytes(buf.readerIndex(), wire);
            assertArrayEquals(data, wire, "no length in front");
            assertArrayEquals(data, LandPayload.STREAM_CODEC.decode(buf).data());
            assertEquals(0, buf.readableBytes());
        }
        RegistryFriendlyByteBuf buf = buffer((byte) 9, (byte) 1, (byte) 2);
        buf.readByte();
        assertArrayEquals(new byte[]{1, 2}, LandPayload.STREAM_CODEC.decode(buf).data(), "only what remains");
    }

    @Test
    @SuppressWarnings("unchecked")
    void theChannelIsOptionalAndATakenOneIsLeftAlone() throws ReflectiveOperationException {
        var field = NetworkRegistry.class.getDeclaredField("PAYLOAD_REGISTRATIONS");
        field.setAccessible(true);
        var play = ((Map<ConnectionProtocol, Map<?, PayloadRegistration<?>>>) field.get(null)).get(ConnectionProtocol.PLAY);
        assertTrue(LandNet.register(new RegisterPayloadHandlersEvent()));
        PayloadRegistration<?> made = play.get(LandPayload.TYPE.id());
        assertEquals("2", made.version());
        assertTrue(made.optional());
        assertEquals(Optional.empty(), made.flow(), "both ways");
        assertFalse(LandNet.register(new RegisterPayloadHandlersEvent()));
        assertSame(made, play.get(LandPayload.TYPE.id()));
    }

    @Test
    void onlyAServerWithTheChannelIsAsked() throws ReflectiveOperationException {
        assertFalse(LandNet.send(new byte[]{1}), "before a login");
        channel = false;
        LandNet.login();
        assertFalse(LandNet.send(new byte[]{1}));
        assertFalse(offered());
        channel = true;
        LandNet.login();
        assertTrue(offered());
        assertTrue(LandNet.send(new byte[]{1, 2}));
        assertArrayEquals(new byte[]{1, 2}, sent.getFirst());
        channel = false;
        assertFalse(LandNet.send(new byte[]{1}), "the channel went away");
        channel = true;
        gone = true;
        assertFalse(LandNet.send(new byte[]{1}), "the connection went away");
        gone = false;
        broken = true;
        assertFalse(LandNet.send(new byte[]{1}), "a refusal is not a crash");
        broken = false;
        LandNet.logout();
        assertFalse(LandNet.send(new byte[]{1}));
        assertEquals(1, sent.size());
    }

    @Test
    void anAnswerMakesTheSessionAndALateOneDoesNot() {
        LandNet.received(hello());
        assertFalse(LandServer.has("minecraft:overworld"), "nobody has logged in");
        LandNet.login();
        LandNet.received(hello());
        assertTrue(LandServer.has("minecraft:overworld"));
    }
}
