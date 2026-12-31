package ee.vance.antimatter.sim;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PhaseGateTest {
    @Test
    void onlyTheOneClassIsExempt() {
        assertEquals(PhaseGate.MIXIN, PhaseGate.compatible("net.minecraft.world.level.CollisionGetter"));
        assertNull(PhaseGate.compatible("net.minecraft.world.entity.Entity"));
        assertNull(PhaseGate.compatible("net.minecraft.world.level.BlockCollisions"));
        assertFalse(PhaseGate.phasing(null), "nobody in particular walks through no wall");
    }
}
