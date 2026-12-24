package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.Extra;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_312" })
public class ScrollMixin
{
    @Inject(method = { "method_1598" }, at = { @At("HEAD") }, cancellable = true, require = 0)
    private void cluster$scroll(final long n, final double n2, final double n3, final CallbackInfo callbackInfo) {
        if (Extra.scroll(n3)) {
            callbackInfo.cancel();
        }
    }
}
