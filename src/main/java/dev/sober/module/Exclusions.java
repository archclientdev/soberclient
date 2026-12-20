/*
 * Decompiled with CFR 0.152.
 */
package dev.sober.module;

import dev.sober.module.Module;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class Exclusions {
    static final Set<String> names = Set.of("UnshadedBlocks RealisticWater RenderDistanceToggle McLaren MainMenu ActivityInspector AmethystBypass BedrockVoidESP BlockEntityESP SkeletonESP SuspiciousESP JetSki AntiTrap".split(" "));
    static final Map<Class<?>, Module> retired = new HashMap();

    Exclusions() {
    }

    static boolean blocked(Module module) {
        String string = module.getClass().getName();
        return string.startsWith("dev.sober.modules.") && names.contains(string.substring("dev.sober.modules.".length()));
    }

    static boolean add(List<Module> list, Module module) {
        if (!Exclusions.blocked(module)) {
            return list.add(module);
        }
        retired.put(module.getClass(), module);
        return false;
    }

    static Module lookup(Class<?> clazz) {
        return retired.get(clazz);
    }

    static boolean allow(boolean bl, Module module) {
        return bl && !Exclusions.blocked(module);
    }
}

