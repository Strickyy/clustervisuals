package dev.cluster;

import net.minecraft.class_1297;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;

/** Predicts where a falling player will touch the ground and draws a soft filled circle there. */
final class Landing {
    private static final double[][] FEET = { { 0, 0 }, { 0.29, 0.29 }, { -0.29, 0.29 }, { 0.29, -0.29 }, { -0.29, -0.29 } };
    private static double peak = -1.0E9;
    private static boolean armed;
    private static float appear;
    private static float step;
    private static class_243 last;

    static void update(final class_310 mc, final float dt) {
        step = dt;
        final double y = mc.field_1724.method_73189().field_1351;
        if (mc.field_1724.method_24828()) {
            peak = y;
            armed = false;
        } else {
            peak = Math.max(peak, y);
        }
    }

    static void render(final class_310 mc) {
        final Module module = Module.LANDING;
        if (!module.enabled) {
            appear = 0.0f;
            return;
        }
        class_243 target = null;
        if (!mc.field_1724.method_24828() && (armed || mc.field_1724.method_18798().field_1351 < -0.08)) {
            target = predict(mc);
            if (target != null && peak - target.field_1351 >= module.get("Min Height")) {
                armed = true;
            }
        }
        final boolean show = target != null && armed;
        if (show) {
            last = target;
        }
        appear += ((show ? 1.0f : 0.0f) - appear) * Math.min(1.0f, step * 12.0f);
        if (appear > 0.02f && last != null) {
            draw(mc, last.method_1031(0.0, 0.025, 0.0), module.get("Radius") * (1.25 - 0.25 * appear), module.color(), module.get("Fill"));
        }
    }

    private static class_243 hit(final class_310 mc, final class_243 from, final class_243 to) {
        final net.minecraft.class_3965 result = mc.field_1687.method_17742(new class_3959(from, to, class_3959.class_3960.field_17558,
                class_3959.class_242.field_1348, (class_1297) mc.field_1724));
        return result.method_17783() == class_239.class_240.field_1333 ? null : result.method_17784();
    }

    /** Repeats vanilla air movement tick by tick until the feet meet a block. */
    private static class_243 predict(final class_310 mc) {
        class_243 pos = mc.field_1724.method_30950(Visuals.partial(mc));
        final class_243 velocity = mc.field_1724.method_18798();
        double vx = velocity.field_1352;
        double vy = velocity.field_1351;
        double vz = velocity.field_1350;
        for (int tick = 0; tick < 100; ++tick) {
            final class_243 side = pos.method_1031(vx, 0.0, vz);
            if (vx * vx + vz * vz > 1.0E-6) {
                if (hit(mc, pos.method_1031(0.0, 0.5, 0.0), side.method_1031(0.0, 0.5, 0.0)) != null) {
                    vx = 0.0;
                    vz = 0.0;
                } else {
                    pos = side;
                }
            }
            if (vy < 0.0) {
                double top = -1.0E9;
                for (final double[] foot : FEET) {
                    final class_243 from = pos.method_1031(foot[0], 0.02, foot[1]);
                    final class_243 found = hit(mc, from, from.method_1031(0.0, vy - 0.02, 0.0));
                    if (found != null) {
                        top = Math.max(top, found.field_1351);
                    }
                }
                if (top > -1.0E9) {
                    return pos.method_1031(0.0, top - pos.field_1351, 0.0);
                }
            }
            pos = pos.method_1031(0.0, vy, 0.0);
            vy = (vy - 0.08) * 0.98;
            vx *= 0.91;
            vz *= 0.91;
        }
        return null;
    }

    private static void draw(final class_310 mc, final class_243 center, final double radius, final int color, final float fill) {
        final float[] middle = Visuals.behindPlayer(mc, center) ? null : Visuals.project(center);
        final int segments = 56;
        final float[][] rim = new float[segments][];
        for (int i = 0; i < segments; ++i) {
            final class_243 p = Visuals.onCircle(center, radius, Math.PI * 2.0 * i / segments);
            rim[i] = Visuals.behindPlayer(mc, p) || !Visuals.visible(mc, p) ? null : Visuals.project(p);
        }
        for (int i = 0; middle != null && i < segments; ++i) {
            final float[] next = rim[(i + 1) % segments];
            if (rim[i] != null && next != null) {
                Fx.triangle(middle, rim[i], next, Draw.alpha(color, fill * 0.45f * appear), Draw.alpha(color, fill * appear));
            }
        }
        Visuals.ring(center, radius, 0.012f, Draw.alpha(color, 0.9f * appear));
        Visuals.ring(center, radius * 0.38, 0.006f, Draw.alpha(color, 0.45f * appear));
    }
}
