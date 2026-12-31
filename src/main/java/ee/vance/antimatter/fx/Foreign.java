package ee.vance.antimatter.fx;

import ee.vance.antimatter.core.ForeignPatches;

import java.util.List;
import java.util.Set;

/**
 * Step-aside test for the effects and text fast paths: does another mod's mixin touch a method whose body a fast path
 * stands in for? Injector annotations whose {@code method} value names one of the methods (or is a wildcard or regex),
 * and merged or overwritten methods with the same name, count. Accessor and invoker interfaces do not (they change no
 * behaviour). An empty method set means any foreign mixin on the class counts. See {@link ForeignPatches}.
 */
public final class Foreign {
    private Foreign() {
    }

    /** The first foreign mixin on {@code className} touching one of {@code methods}, or null when there is none. */
    public static String touching(String className, Set<String> methods) {
        return first(ForeignPatches.hits(className, methods), null);
    }

    static String first(List<ForeignPatches.Hit> all, String compatible) {
        for (var h : all) {
            if (h.kind().equals("unreadable")) return h.mixin() + " (unreadable)";
            if (!h.mixin().equals(compatible)) return h.kind().equals("mixin") ? h.mixin() : h.mixin() + "." + h.handler();
        }
        return null;
    }

    /** First hit over several classes, as "class: mixin", or null. */
    public static String touchingAny(Set<String> methods, String... classNames) {
        for (String c : classNames) {
            String hit = touching(c, methods);
            if (hit != null) {
                return c.substring(c.lastIndexOf('.') + 1) + " <- " + hit;
            }
        }
        return null;
    }
}
