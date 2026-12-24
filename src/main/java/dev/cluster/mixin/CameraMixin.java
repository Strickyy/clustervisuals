package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import dev.cluster.FreeLook;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_4184" })
public class CameraMixin
{
    @ModifyVariable(method = { "method_19325" }, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private float cluster$yaw(final float n) {
        return FreeLook.yaw(n);
    }
    
    @ModifyVariable(method = { "method_19325" }, at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private float cluster$pitch(final float n) {
        return FreeLook.pitch(n);
    }
}
