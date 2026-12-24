package dev.cluster;

import net.minecraft.class_408;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.nanovg.NanoVGGL3;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;
import net.minecraft.class_310;

public final class Overlay
{
    private static boolean initialized;
    private static boolean openKeyWasDown;
    private static long lastNanos;
    
    public static void frame() {
        final class_310 mc = class_310.method_1551();
        final long now = System.nanoTime();
        final float dt = Math.min((now - Overlay.lastNanos) / 1.0E9f, 0.1f);
        Overlay.lastNanos = now;
        final boolean bl;
        final boolean down = bl = (GLFW.glfwGetKey(mc.method_22683().method_4490(), 344) == 1);
        if (down && !Overlay.openKeyWasDown) {
            if (mc.field_1755 == null) {
                mc.method_1507((class_437)new ClickGuiScreen());
            }
            else if (mc.field_1755 instanceof ClickGuiScreen) {
                mc.method_1507((class_437)null);
            }
        }
        Overlay.openKeyWasDown = down;
        final int w = mc.method_22683().method_4489();
        final int h = mc.method_22683().method_4506();
        if (w <= 0 || h <= 0) {
            return;
        }
        if (mc.field_1687 != null) {
            Visuals.hitColor(mc);
        }
        final GlState state = new GlState();
        try {
            if (!Overlay.initialized) {
                Overlay.initialized = true;
                Extra.load();
                Draw.vg = NanoVGGL3.nvgCreate(1);
                if (Draw.vg != 0L) {
                    Draw.loadFont();
                }
            }
            if (Draw.vg == 0L) {
                return;
            }
            GL33C.glBindFramebuffer(36009, 0);
            GL33C.glViewport(0, 0, w, h);
            GL33C.glColorMask(true, true, true, false);
            GL33C.glDisable(3089);
            if (mc.field_1687 != null && Module.CUSTOM_WORLD.enabled && (mc.field_1755 == null || mc.field_1755 instanceof ClickGuiScreen || mc.field_1755 instanceof class_408)) {
                PostFx.apply(w, h);
            }
            Fx.reset();
            final float ui = Math.max(0.6f, h / 900.0f);
            if (mc.field_1724 != null && mc.field_1687 != null) {
                Visuals.update(mc, dt);
                if (!mc.field_1690.field_1842) {
                    Extra.renderWorld(mc, w, h);
                    Extra.renderHud(mc, w, h, ui);
                }
            }
            Draw.flush(w, h);
            if (mc.field_1755 instanceof ClickGuiScreen) {
                Extra.clickGui(mc, w, h, ui, dt);
                Draw.flush(w, h);
            }
        }
        finally {
            state.restore();
        }
    }
    
    static {
        Overlay.lastNanos = System.nanoTime();
    }
}
