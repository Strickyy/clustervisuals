package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.Overlay;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ RenderSystem.class })
public class RenderSystemMixin
{
    @Inject(method = { "flipFrame" }, at = { @At("HEAD") })
    private static void cluster$draw(final CallbackInfo ci) {
        Overlay.frame();
    }
}
