package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.Module;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_757" })
public class ProjectionMixin
{
    @Inject(method = { "method_22973" }, at = { @At("RETURN") }, require = 0)
    private void cluster$stretch(final float n, final CallbackInfoReturnable<Matrix4f> callbackInfoReturnable) {
        if (Module.ASPECT.enabled) {
            final Matrix4f matrix4f = (Matrix4f)callbackInfoReturnable.getReturnValue();
            matrix4f.m00(matrix4f.m00() * Module.ASPECT.get("Stretch"));
        }
    }
}
