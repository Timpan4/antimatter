package ee.vance.antimatter.replay;

import com.hollingsworth.arsnouveau.common.light.LightManager;
import ee.vance.antimatter.core.ForeignPatches;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LightGateTest {
    private static final String ARS = "com.hollingsworth.arsnouveau.common.mixin.light.LevelRendererMixin";
    private static final String SUPPLEMENTARIES = "net.mehvahdjukaar.supplementaries.mixins.neoforge.LevelRendererMixin";

    private static ForeignPatches.Hit hit(String mixin) {
        return new ForeignPatches.Hit(mixin, "h", "()V", "Inject", "HEAD", "", false, false);
    }

    @Test
    void onlyKnownPatchesCanRestoreTheShortcut() throws ReflectiveOperationException {
        boolean before = HookCheck.lightShortcut;
        try {
            HookCheck.lightShortcut = false;
            new LightGate().detect(List.of());
            assertFalse(HookCheck.lightShortcut);
            new LightGate().detect(List.of(hit(ARS), hit("other.LightMixin")));
            assertFalse(HookCheck.lightShortcut);
            new LightGate().detect(List.of(hit(SUPPLEMENTARIES)));
            assertTrue(HookCheck.lightShortcut);

            HookCheck.lightShortcut = false;
            var gate = new LightGate();
            gate.detect(List.of(hit(ARS), hit(SUPPLEMENTARIES)));
            assertTrue(gate.changed());
            assertTrue(HookCheck.lightShortcut);
            assertFalse(gate.changed());
            LightManager.on = true;
            assertTrue(gate.changed());
            assertFalse(HookCheck.lightShortcut);
            assertFalse(gate.changed());
        } finally {
            HookCheck.lightShortcut = before;
            LightManager.on = false;
        }
    }
}
