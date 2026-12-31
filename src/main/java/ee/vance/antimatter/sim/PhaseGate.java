package ee.vance.antimatter.sim;

import ee.vance.antimatter.core.Log;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;

/**
 * Just Dire Things lets a player with its phase attribute walk through walls, by a patch in {@code CollisionGetter} that does nothing
 * for anybody else. Collisions may be computed here in spite of it as long as those players go the usual way.
 */
public final class PhaseGate {
    public static final String MIXIN = "com.direwolf20.justdirethings.mixin.CollisionMixin";
    private static final String TARGET = "net.minecraft.world.level.CollisionGetter";
    private static volatile Holder<Attribute> phase;

    private PhaseGate() {
    }

    /** Without the attribute we cannot distinguish phasing players, so leave all collisions to vanilla. */
    @SuppressWarnings("unchecked")
    static String compatible(String className) {
        if (!TARGET.equals(className)) return null;
        if (phase != null) return MIXIN;
        try {
            phase = (Holder<Attribute>) Class.forName("com.direwolf20.justdirethings.setup.Registration").getField("PHASE").get(null);
        } catch (ClassNotFoundException absent) {
            // nothing to be compatible with
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            Log.warn("sim.collide: the phase attribute of Just Dire Things cannot be read (" + e + ")");
        }
        return phase != null ? MIXIN : null;
    }

    /** This player may pass through walls now. */
    static boolean phasing(Entity entity) {
        Holder<Attribute> p = phase;
        if (p == null || !(entity instanceof Player player)) {
            return false;
        }
        AttributeInstance value = player.getAttribute(p);
        return value != null && value.getValue() > 0;
    }
}
