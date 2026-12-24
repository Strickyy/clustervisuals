package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.Module;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_329;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ class_329.class })
public class GuiMixin
{
    @Inject(method = { "method_1736" }, at = { @At("HEAD") }, cancellable = true)
    private void cluster$crosshair(final CallbackInfo ci) {
        if (Module.CROSSHAIR.enabled) {
            ci.cancel();
        }
    }
}
