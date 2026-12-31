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
    void onlyTheTwoKnownPatchesAreAccepted() {
        assertTrue(LightGate.known(List.of(hit(ARS))));
        assertTrue(LightGate.known(List.of(hit(ARS), hit(SUPPLEMENTARIES))));
        assertFalse(LightGate.known(List.of(hit(ARS), hit("dev.lambdaurora.lambdynlights.mixin.LevelRendererMixin"))));
        assertFalse(LightGate.known(List.of()), "something changed the method and nobody knows what");
    }

    @Test
    void theShortcutFollowsArsNouveausDynamicLights() {
        boolean before = HookCheck.lightShortcut;
        int state = LightGate.state;
        try {
            HookCheck.lightShortcut = false;
            LightGate.state = 1;
            LightGate.ars = true;
            LightManager.on = false;
            assertTrue(LightGate.changed());
            assertTrue(HookCheck.lightShortcut);
            assertFalse(LightGate.changed(), "nothing is thrown away while nothing changes");
            LightManager.on = true;
            assertTrue(LightGate.changed());
            assertFalse(HookCheck.lightShortcut);
            assertFalse(LightGate.changed());
            LightGate.ars = false;
            assertTrue(LightGate.changed(), "Supplementaries alone needs no asking");
            assertTrue(HookCheck.lightShortcut);
        } finally {
            HookCheck.lightShortcut = before;
            LightGate.state = state;
            LightGate.ars = false;
            LightManager.on = false;
        }
    }
}
