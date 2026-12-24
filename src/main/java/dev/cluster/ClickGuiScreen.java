package dev.cluster;

import net.minecraft.class_332;
import net.minecraft.class_2561;
import net.minecraft.class_437;

public class ClickGuiScreen extends class_437
{
    public ClickGuiScreen() {
        super((class_2561)class_2561.method_43470("Cluster Visuals"));
        ClickGui.opened();
    }
    
    public void method_25394(final class_332 g, final int mouseX, final int mouseY, final float partialTick) {
    }
    
    public void method_25420(final class_332 g, final int mouseX, final int mouseY, final float partialTick) {
    }
    
    public boolean method_25421() {
        return false;
    }
    
    public void method_25432() {
        Config.save();
    }
}
