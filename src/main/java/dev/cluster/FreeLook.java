package dev.cluster;

import org.lwjgl.glfw.GLFW;
import net.minecraft.class_310;
import net.minecraft.class_5498;

public final class FreeLook
{
    private static boolean active;
    private static float yaw;
    private static float pitch;
    private static class_5498 previous;
    
    static void update(final class_310 class_310) {
        final boolean active = Module.FREE_LOOK.enabled && class_310.field_1755 == null && GLFW.glfwGetKey(class_310.method_22683().method_4490(), 342) == 1;
        if (active && !FreeLook.active) {
            FreeLook.previous = class_310.field_1690.method_31044();
            FreeLook.yaw = class_310.field_1724.method_36454();
            FreeLook.pitch = class_310.field_1724.method_36455();
            class_310.field_1690.method_31043(class_5498.field_26665);
        }
        else if (!active && FreeLook.active) {
            class_310.field_1690.method_31043(FreeLook.previous);
        }
        FreeLook.active = active;
    }
    
    public static float yaw(final float n) {
        return FreeLook.active ? FreeLook.yaw : n;
    }
    
    public static float pitch(final float n) {
        return FreeLook.active ? FreeLook.pitch : n;
    }
    
    public static boolean turn(final Object o, final double n, final double n2) {
        if (!FreeLook.active || o != class_310.method_1551().field_1724) {
            return false;
        }
        FreeLook.yaw += (float)n * 0.15f;
        FreeLook.pitch = Math.max(-90.0f, Math.min(90.0f, FreeLook.pitch + (float)n2 * 0.15f));
        return true;
    }
}
