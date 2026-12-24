package dev.cluster;

import java.util.ArrayList;
import org.lwjgl.nanovg.NVGPaint;
import java.nio.FloatBuffer;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.nanovg.NanoVG;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;

final class Draw
{
    static long vg;
    private static final List<Runnable> queue;
    
    static void loadFont() {
        for (final String first : new String[] { "C:/Windows/Fonts/seguisb.ttf", "C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf", "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", "/usr/share/fonts/TTF/DejaVuSans.ttf", "/System/Library/Fonts/Supplemental/Arial.ttf" }) {
            if (Files.exists(Path.of(first, new String[0]), new LinkOption[0]) && NanoVG.nvgCreateFont(Draw.vg, (CharSequence)"ui", (CharSequence)first) != -1) {
                return;
            }
        }
        System.err.println("[Cluster] no system font found, text will be invisible");
    }
    
    private static NVGColor color(final int n, final MemoryStack memoryStack) {
        return NanoVG.nvgRGBA((byte)(n >> 16), (byte)(n >> 8), (byte)n, (byte)(n >>> 24), NVGColor.malloc(memoryStack));
    }
    
    static int alpha(final int n, final float b) {
        return (n & 0xFFFFFF) | (int)((n >>> 24) * Math.max(0.0f, Math.min(1.0f, b))) << 24;
    }
    
    static void flush(final int n, final int n2) {
        Fx.flush(n, n2);
        if (!Draw.queue.isEmpty()) {
            NanoVG.nvgBeginFrame(Draw.vg, (float)n, (float)n2, 1.0f);
            Draw.queue.forEach(Runnable::run);
            NanoVG.nvgEndFrame(Draw.vg);
            Draw.queue.clear();
        }
    }
    
    private static void later(final Runnable runnable) {
        final float x = Fx.offsetX;
        final float y = Fx.offsetY;
        final float scale = Fx.scale;
        final float opacity = Fx.opacity;
        queue.add(() -> {
            NanoVG.nvgSave(vg);
            NanoVG.nvgTranslate(vg, x, y);
            NanoVG.nvgScale(vg, scale, scale);
            NanoVG.nvgGlobalAlpha(vg, opacity);
            runnable.run();
            NanoVG.nvgRestore(vg);
        });
    }

    static void text(final String s, final float x, final float y, final float size, final int argb) {
        later(() -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                font(size);
                NanoVG.nvgFillColor(vg, color(argb, stack));
                NanoVG.nvgText(vg, x, y, (CharSequence) s);
            }
        });
    }

    private static void font(final float n) {
        NanoVG.nvgFontFace(Draw.vg, (CharSequence)"ui");
        NanoVG.nvgFontSize(Draw.vg, n);
        NanoVG.nvgTextAlign(Draw.vg, 17);
    }
    
    static float width(final String s, final float n) {
        font(n);
        return NanoVG.nvgTextBounds(Draw.vg, 0.0f, 0.0f, (CharSequence)s, (FloatBuffer)null);
    }
    
    static void image(final int image, final float ix, final float iy, final float iw, final float ih,
            final float x, final float y, final float w, final float h, final int tint) {
        later(() -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                final NVGPaint paint = NanoVG.nvgImagePattern(vg, ix, iy, iw, ih, 0.0f, image, 1.0f, NVGPaint.malloc(stack));
                paint.innerColor(color(tint, stack));
                paint.outerColor(color(tint, stack));
                NanoVG.nvgBeginPath(vg);
                NanoVG.nvgRect(vg, x, y, w, h);
                NanoVG.nvgFillPaint(vg, paint);
                NanoVG.nvgFill(vg);
            }
        });
    }

    static void logo(final float x, final float y, final float size) {
        Fx.box(x, y, size, size, size * 0.24f, -592136);
        later(() -> {
            final float[][] points = { { 0.74f, 0.37f }, { 0.62f, 0.27f }, { 0.39f, 0.27f }, { 0.27f, 0.39f },
                    { 0.27f, 0.61f }, { 0.39f, 0.73f }, { 0.62f, 0.73f }, { 0.74f, 0.63f } };
            try (MemoryStack stack = MemoryStack.stackPush()) {
                NanoVG.nvgBeginPath(vg);
                NanoVG.nvgMoveTo(vg, x + points[0][0] * size, y + points[0][1] * size);
                for (int i = 1; i < points.length; ++i) {
                    NanoVG.nvgLineTo(vg, x + points[i][0] * size, y + points[i][1] * size);
                }
                NanoVG.nvgStrokeWidth(vg, size * 0.14f);
                NanoVG.nvgStrokeColor(vg, color(-15987697, stack));
                NanoVG.nvgStroke(vg);
            }
        });
    }

    static void panel(final float n, final float n2, final float n3, final float n4, final float n5, final Module module) {
        final float value = module.get("Opacity");
        final boolean b = module.get("Style") == 1.0f;
        final float n6 = n5 * 0.7f;
        Fx.shadow(n, n2, n3, n4, n6, 10.0f, alpha(-16777216, 0.35f * value));
        Fx.box(n, n2, n3, n4, n6, alpha(b ? -16053233 : -15460836, 0.92f * value));
        Fx.outline(n, n2, n3, n4, n6, 1.0f, alpha(587202559, value));
        Fx.box(n + n5, n2, n3 - 2.0f * n5, 2.0f, 1.0f, alpha(module.color(), value));
    }
    
    static {
        queue = new ArrayList<Runnable>();
    }
}
