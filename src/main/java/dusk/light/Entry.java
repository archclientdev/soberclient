/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 */
package dusk.light;

import dusk.light.ItemGlowRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

public final class Entry
implements ClientModInitializer {
    public void onInitializeClient() {
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(worldRenderContext -> ItemGlowRenderer.drawWorldMask());
    }
}

