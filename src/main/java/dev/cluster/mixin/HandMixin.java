package dev.cluster.mixin;

import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_1799;
import net.minecraft.class_1268;
import net.minecraft.class_742;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import dev.cluster.Extra;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = { "net.minecraft.class_759" })
public class HandMixin
{
    @Unique
    private boolean cluster$pushed;
    
    @Inject(method = { "method_3228" }, at = { @At("HEAD") }, require = 0)
    private void cluster$before(final class_742 class_742, final float n, final float n2, final class_1268 class_743, final float n3, final class_1799 class_744, final float n4, final class_4587 class_745, final class_11659 class_746, final int n5, final CallbackInfo callbackInfo) {
        this.cluster$pushed = Extra.pushHand(class_745, class_743);
    }
    
    @Inject(method = { "method_3228" }, at = { @At("RETURN") }, require = 0)
    private void cluster$after(final class_742 class_742, final float n, final float n2, final class_1268 class_743, final float n3, final class_1799 class_744, final float n4, final class_4587 class_745, final class_11659 class_746, final int n5, final CallbackInfo callbackInfo) {
        if (this.cluster$pushed) {
            class_745.method_22909();
            this.cluster$pushed = false;
        }
    }
}
