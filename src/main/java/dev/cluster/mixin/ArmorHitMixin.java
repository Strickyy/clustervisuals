package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import dev.cluster.ArmorTint;
import net.minecraft.class_11659;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_10197" })
public class ArmorHitMixin
{
    @ModifyVariable(method = { "method_64078" }, at = @At("HEAD"), argsOnly = true, require = 0)
    private class_11659 cluster$armor(final class_11659 class_11659) {
        return ArmorTint.wrap(class_11659);
    }
}
