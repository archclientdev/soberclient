/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10442
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package dusk.mix;

import dusk.Dusk;
import net.minecraft.class_10442;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={class_10442.class})
abstract class Items {
    Items() {
    }

    @ModifyVariable(method={"method_65596"}, at=@At(value="STORE"), ordinal=0)
    private class_2960 model(class_2960 class_29602) {
        return Dusk.item(class_29602);
    }
}

