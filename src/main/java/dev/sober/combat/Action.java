/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package dev.sober.combat;

import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

class Action {
    class_1297 entity;
    CallbackInfoReturnable<Float> callback;
    boolean cancelled;

    Action() {
    }

    void cancel() {
        this.cancelled = true;
    }
}

