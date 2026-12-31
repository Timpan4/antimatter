package ee.vance.antimatter.memory;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModelShareTest {
    @Test
    void pureFacesKeepQuadIdentityAndOrderWithoutChangingBuilderLists() {
        // Subclasses need no vertex accessor mixin in the test JVM.
        var a = new BakedQuad(new int[0], 0, Direction.UP, null, true) { };
        var b = new BakedQuad(new int[0], 1, Direction.DOWN, null, true) { };
        var faces = new EnumMap<Direction, List<BakedQuad>>(Direction.class);
        faces.put(Direction.NORTH, new ArrayList<>());
        faces.put(Direction.UP, new ArrayList<>(List.of(a)));
        faces.put(Direction.DOWN, new ArrayList<>(List.of(b, a, b)));
        try {
            ModelShare.lazyBake(false);
            assertSame(faces, ModelShare.faces(faces));
            ModelShare.lazyBake(true);
            var compact = ModelShare.faces(faces);
            assertEquals(faces, compact);
            assertSame(List.of(), compact.get(Direction.NORTH));
            assertNotSame(faces.get(Direction.UP), compact.get(Direction.UP));
            assertSame(a, compact.get(Direction.UP).getFirst());
            assertEquals(List.of(b, a, b), compact.get(Direction.DOWN));
            faces.get(Direction.UP).add(b);
            assertEquals(List.of(a), compact.get(Direction.UP));
        } finally {
            ModelShare.lazyBake(null);
        }
    }
}
