package ee.vance.antimatter.animtex;

/**
 * Sprite reads by code that is known to build quads while a model is baked, as vanilla's {@code FaceBakery} does. Those quads are
 * caught when they are emitted. Any other read during a bake may end up in a mesh nobody sees again, so it still counts.
 */
final class ModelReads {
    private static final int DEPTH = 16;
    private static final StackWalker STACK = StackWalker.getInstance();

    private ModelReads() {
    }

    static boolean buildsQuads(String owner, String method) {
        return switch (owner) {
            case "net.neoforged.neoforge.client.model.obj.ObjModel" -> method.equals("makeQuad");
            case "net.neoforged.neoforge.client.model.DynamicFluidContainerModel",
                 "net.neoforged.neoforge.client.model.ItemLayerModel",
                 "blusunrize.immersiveengineering.client.models.PotionBucketModel" -> method.equals("bake");
            case "appeng.parts.automation.PlaneBakedModel" -> method.equals("<init>");
            default -> false;
        };
    }

    /** Only asked before a sprite is given up for good, so the walk is rare. */
    static boolean provisional() {
        return STACK.walk(frames -> frames.limit(DEPTH)
                .takeWhile(f -> !f.getMethodName().equals("bakeUncached"))
                .anyMatch(f -> buildsQuads(f.getClassName(), f.getMethodName())));
    }
}
