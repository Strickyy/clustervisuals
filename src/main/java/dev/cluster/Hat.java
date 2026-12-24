package dev.cluster;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_243;
import net.minecraft.class_310;

/** China Hat: a shaded, slightly curved cone or a double halo ring. Hidden behind blocks and plants. */
final class Hat {
    private static final int SEGMENTS = 40;
    private static final int ROWS = 5;

    private record Face(float[][] points, int low, int high, double distance) {}

    static void render(final class_310 mc) {
        final Module hat = Module.CHINA_HAT;
        if (!hat.enabled || mc.field_1690.method_31044().method_31034()) {
            return;
        }
        final class_243 head = mc.field_1724.method_30950(Visuals.partial(mc))
                .method_1031(0.0, mc.field_1724.method_17682() + 0.04, 0.0);
        final double radius = hat.get("Radius");
        final double height = hat.get("Height");
        if (hat.mode() == 1) {
            halo(mc, head.method_1031(0.0, height + Math.sin(System.currentTimeMillis() / 600.0) * 0.015, 0.0), radius * 0.68, hat.color());
        } else {
            cone(mc, head, radius, height, hat.color());
        }
    }

    private static float[] screen(final class_310 mc, final class_243 p) {
        return Visuals.behindPlayer(mc, p) || !Visuals.visible(mc, p) ? null : Visuals.project(p);
    }

    private static void cone(final class_310 mc, final class_243 base, final double radius, final double height, final int color) {
        final class_243[][] world = new class_243[ROWS + 1][SEGMENTS];
        final float[][][] points = new float[ROWS + 1][SEGMENTS][];
        for (int row = 0; row <= ROWS; ++row) {
            final double t = row / (double) ROWS;
            final class_243 center = base.method_1031(0.0, height * Math.pow(t, 1.3), 0.0);
            for (int i = 0; i < SEGMENTS; ++i) {
                world[row][i] = Visuals.onCircle(center, radius * (1.0 - t), Math.PI * 2.0 * i / SEGMENTS);
                points[row][i] = screen(mc, world[row][i]);
            }
        }
        final List<Face> faces = new ArrayList<>();
        final double slope = Math.atan2(height, radius);
        for (int i = 0; i < SEGMENTS; ++i) {
            final int next = (i + 1) % SEGMENTS;
            final double angle = Math.PI * 2.0 * (i + 0.5) / SEGMENTS;
            final double nx = Math.cos(angle) * Math.sin(slope);
            final double ny = Math.cos(slope);
            final double nz = Math.sin(angle) * Math.sin(slope);
            final double light = Math.max(0.0, nx * 0.55 + ny * 0.6 + nz * 0.35);
            for (int row = 0; row < ROWS; ++row) {
                final float[][] quad = { points[row][i], points[row][next], points[row + 1][next], points[row + 1][i] };
                if (quad[0] == null || quad[1] == null || quad[2] == null || quad[3] == null) {
                    continue;
                }
                final class_243 eye = Visuals.eye.method_1020(world[row][i]);
                final boolean outside = eye.field_1352 * nx + eye.field_1351 * ny + eye.field_1350 * nz > 0.0;
                final float shade = outside ? (float) (light * 0.5 - 0.3) : -0.55f;
                final int low = Draw.alpha(Theme.shade(color, shade + 0.22f * row / ROWS), 0.8f);
                final int high = Draw.alpha(Theme.shade(color, shade + 0.22f * (row + 1) / ROWS), 0.8f);
                faces.add(new Face(quad, low, high, Visuals.eye.method_1025(world[row][i])));
            }
        }
        faces.sort((a, b) -> Double.compare(b.distance(), a.distance()));
        for (final Face face : faces) {
            final float[][] p = face.points();
            Fx.quad4(p[0], p[1], p[2], p[3], face.low(), face.high());
        }
        Visuals.ring(base, radius, 0.009f, Theme.shade(color, 0.25f));
        final float[] tip = screen(mc, base.method_1031(0.0, height, 0.0));
        if (tip != null) {
            Fx.orb(tip[0], tip[1], Visuals.px(0.012f, tip, 1.0f), Draw.alpha(Theme.shade(color, 0.6f), 0.8f));
        }
    }

    private static void halo(final class_310 mc, final class_243 center, final double radius, final int color) {
        final float[][] outer = new float[SEGMENTS][];
        final float[][] inner = new float[SEGMENTS][];
        for (int i = 0; i < SEGMENTS; ++i) {
            final double angle = Math.PI * 2.0 * i / SEGMENTS;
            outer[i] = screen(mc, Visuals.onCircle(center, radius, angle));
            inner[i] = screen(mc, Visuals.onCircle(center, radius * 0.78, angle));
        }
        final int soft = Draw.alpha(color, 0.3f);
        for (int i = 0; i < SEGMENTS; ++i) {
            final int next = (i + 1) % SEGMENTS;
            if (outer[i] != null && outer[next] != null && inner[i] != null && inner[next] != null) {
                Fx.quad4(outer[i], outer[next], inner[next], inner[i], soft, Draw.alpha(color, 0.06f));
            }
        }
        Visuals.ring(center, radius, 0.016f, Theme.shade(color, 0.2f));
        Visuals.ring(center, radius * 0.78, 0.006f, Draw.alpha(color, 0.7f));
    }
}
