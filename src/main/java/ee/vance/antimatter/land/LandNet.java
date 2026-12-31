package ee.vance.antimatter.land;

import ee.vance.antimatter.core.Config;
import ee.vance.antimatter.core.Log;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.concurrent.atomic.AtomicBoolean;

/** Optional client channel. Workers only use the listener published at login. */
public final class LandNet {
    private static volatile ICommonPacketListener server;
    private static final AtomicBoolean WARNED = new AtomicBoolean();

    record Payload(byte[] data) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(ResourceLocation.parse("antimatter:land"));
        // The entire remainder is one message. A byte-array codec would add a length prefix.
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC = StreamCodec.of(
                (buf, payload) -> buf.writeBytes(payload.data), buf -> {
                    byte[] data = new byte[buf.readableBytes()];
                    buf.readBytes(data);
                    return new Payload(data);
                });

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }

    private LandNet() {
    }

    public static void init(IEventBus modBus) {
        if (!Config.landNetwork) return;
        // After every other mod: one that has taken the channel keeps it.
        modBus.addListener(EventPriority.LOWEST, RegisterPayloadHandlersEvent.class, e -> {
            if (!register(e)) return;
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, in -> connection(in.getPlayer().connection));
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, out -> connection(null));
        });
    }

    static boolean register(RegisterPayloadHandlersEvent event) {
        try {
            // Handled on the game's thread, in order: there LandServer.tick replaces the session too.
            event.registrar("2").optional().playBidirectional(Payload.TYPE, Payload.CODEC, (payload, context) -> {
                if (context.flow().isClientbound()) received(context.listener(), payload.data);
            });
            return true;
        } catch (UnsupportedOperationException taken) {
            Log.warn("Distant land: servers cannot send theirs (" + taken.getMessage() + ")");
            return false;
        }
    }

    static void connection(ICommonPacketListener listener) {
        WARNED.set(false);
        server = listener != null && !listener.getConnection().isMemoryConnection() && listener.hasChannel(Payload.TYPE)
                ? listener : null;
    }

    static boolean connected(Object listener) {
        return listener != null && listener == server;
    }

    static void received(ICommonPacketListener from, byte[] data) {
        if (connected(from)) LandServer.received(data);
    }

    static boolean send(byte[] data) {
        ICommonPacketListener to = server;
        if (to == null) return false;
        try {
            if (!to.hasChannel(Payload.TYPE)) return false;
            to.send(new Payload(data));
            return true;
        } catch (RuntimeException e) {
            if (!WARNED.getAndSet(true)) Log.warn("Distant land: a request was not sent (" + e + ")");
            return false;
        }
    }
}
