package com.hollingsworth.arsnouveau.common.light;

/** Stands in for the mod in tests: only what is looked up by name. */
public class LightManager {
    public static boolean on;

    public static boolean shouldUpdateDynamicLight() {
        return on;
    }
}
