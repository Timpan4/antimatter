package ee.vance.antimatter.land;

import ee.vance.antimatter.core.Config;
import ee.vance.antimatter.core.Log;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

/** Carries the land's protocol between {@link LandServer} and NeoForge's network. The channel is optional: a server without it is joined as ever. */
public final class LandNet {
    private static final String VERSION = "2";
    /** Tests replace this: there is no game to ask. */
    static Supplier<ICommonPacketListener> connection = () -> Minecraft.getInstance().getConnection();
    /** The server somebody plays on speaks the protocol. */
    private static volatile boolean active;
    private static volatile boolean warned;

    private LandNet() {
    }

    public static void init(IEventBus modBus) {
        if (!Config.landNetwork) return;
        // After every other mod: one that has taken the channel keeps it.
        modBus.addListener(EventPriority.LOWEST, RegisterPayloadHandlersEvent.class, e -> {
            if (!register(e)) return;
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn.class, in -> login());
            NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, out -> logout());
        });
    }

    static boolean register(RegisterPayloadHandlersEvent event) {
        try {
            // Handled on the game's thread, in order: there LandServer.tick replaces the session too.
            event.registrar(VERSION).optional().playBidirectional(LandPayload.TYPE, LandPayload.STREAM_CODEC, (payload, context) -> {
                if (context.flow().isClientbound()) received(payload.data());
            });
            return true;
        } catch (UnsupportedOperationException taken) {
            Log.warn("Distant land: servers cannot send theirs (" + taken.getMessage() + ")");
            return false;
        }
    }

    /** Within the login, so before the first tick in which LandServer sees the connection: it says hello then, and the local land waits for the answer. */
    static void login() {
        ICommonPacketListener to = connection.get();
        // A world of one's own is read directly.
        active = to != null && !to.getConnection().isMemoryConnection() && to.hasChannel(LandPayload.TYPE);
        warned = false;
        if (active) LandServer.offered(LandServer.CHANNEL.getBytes(StandardCharsets.UTF_8));
    }

    static void logout() {
        active = false;
    }

    static void received(byte[] data) {
        if (active) LandServer.received(data);
    }

    /** The game's thread or a worker of the land: the connection may go away at any point. False when nothing was sent. */
    static boolean send(byte[] data) {
        if (!active) return false;
        try {
            ICommonPacketListener to = connection.get();
            if (to == null || !to.hasChannel(LandPayload.TYPE)) return false;
            to.send(new LandPayload(data));
            return true;
        } catch (RuntimeException e) {
            if (!warned) Log.warn("Distant land: a request was not sent (" + e + ")");
            warned = true;
            return false;
        }
    }
}
