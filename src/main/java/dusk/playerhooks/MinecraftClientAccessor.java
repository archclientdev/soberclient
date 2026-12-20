/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package dusk.playerhooks;

import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_310.class})
public interface MinecraftClientAccessor {
    @Accessor(value="field_1752")
    public int sober$getItemUseCooldown();

    @Accessor(value="field_1752")
    public void sober$setItemUseCooldown(int var1);
}

