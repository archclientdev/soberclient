/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_630
 *  net.minecraft.class_630$class_628
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package dusk.lighthooks;

import java.util.List;
import java.util.Map;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={class_630.class})
public interface M1605 {
    @Accessor(value="field_3663")
    public List<class_630.class_628> soberGlow$cubes();

    @Accessor(value="field_3661")
    public Map<String, class_630> soberGlow$children();
}

