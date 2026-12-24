package dev.cluster.mixin;

import dev.cluster.HandOutline;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.Extra;
import dev.cluster.MotionBlur;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_757" })
public class WorldLayerMixin
{
    @Inject(method = { "method_3172" }, at = { @At("HEAD") }, require = 0)
    private void cluster$world(final CallbackInfo callbackInfo) {
        MotionBlur.apply();
        Extra.renderWorldLayer();
    }
    
    @Inject(method = { "method_3172" }, at = { @At("RETURN") }, require = 0)
    private void cluster$hand(final CallbackInfo callbackInfo) {
        HandOutline.finish();
    }
}
