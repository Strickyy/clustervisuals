package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.Visuals;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ class_757.class })
public class GameRendererMixin
{
    @Inject(method = { "method_3196" }, at = { @At("RETURN") }, cancellable = true)
    private void cluster$fov(final class_4184 camera, final float partialTick, final boolean useSetting, final CallbackInfoReturnable<Float> cir) {
        if (!useSetting) {
            return;
        }
        float fov = (float)cir.getReturnValue();
        if (Visuals.zoom > 1.001f) {
            cir.setReturnValue(fov /= Visuals.zoom);
        }
        Visuals.fov = fov;
    }
}
