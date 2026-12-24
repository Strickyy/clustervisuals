package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.class_638;
import dev.cluster.Module;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1937;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({ class_1937.class })
public class LevelTimeMixin
{
    @Inject(method = { "method_8532" }, at = { @At("HEAD") }, cancellable = true, require = 0)
    private void cluster$time(final CallbackInfoReturnable<Long> cir) {
        final Module m = Module.CUSTOM_WORLD;
        if ((Object)this instanceof class_638 && m.enabled && m.get("Change Time") == 1.0f) {
            cir.setReturnValue((long)m.get("Time"));
        }
    }
}
