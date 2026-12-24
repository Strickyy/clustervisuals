package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.FreeLook;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_1297" })
public class LookMixin
{
    @Inject(method = { "method_5872" }, at = { @At("HEAD") }, cancellable = true, require = 0)
    private void cluster$look(final double n, final double n2, final CallbackInfo callbackInfo) {
        if (FreeLook.turn(this, n, n2)) {
            callbackInfo.cancel();
        }
    }
}
