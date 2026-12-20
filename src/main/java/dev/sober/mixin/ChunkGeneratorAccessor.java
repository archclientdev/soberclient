/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2794
 *  net.minecraft.class_7510$class_6827
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package dev.sober.mixin;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.class_2794;
import net.minecraft.class_7510;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_2794.class})
public interface ChunkGeneratorAccessor {
    @Accessor(value="field_39412")
    public Supplier<List<class_7510.class_6827>> sober$indexedFeatures();
}

