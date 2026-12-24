package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import dev.cluster.Extra;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_9779;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_329" })
public class HudItemsMixin
{
    @Inject(method = { "method_1753" }, at = { @At("TAIL") }, require = 0)
    private void cluster$items(final class_332 class_332, final class_9779 class_333, final CallbackInfo callbackInfo) {
        Extra.drawItems(class_332);
    }
}
