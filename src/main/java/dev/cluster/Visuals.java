package dev.cluster;

import java.lang.reflect.Field;
import net.minecraft.class_1043;
import net.minecraft.class_4608;
import net.minecraft.class_239;
import net.minecraft.class_3959;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.class_1297;
import org.lwjgl.glfw.GLFW;
import net.minecraft.class_408;
import net.minecraft.class_310;
import net.minecraft.class_243;
import net.minecraft.class_1309;
import java.util.List;
import java.lang.reflect.Method;
import java.util.Random;

public final class Visuals
{
    public static float fov;
    public static float zoom;
    private static final Random RANDOM;
    private static final int MAX_HIT_PARTICLES = 180;
    private static Method fovMethod;
    private static float magnify;
    private static final List<Node> trail;
    private static final List<Circle> circles;
    private static final List<Particle> particles;
    private static final List<Particle> ambient;
    private static boolean wasOnGround;
    private static boolean wasAttacking;
    private static boolean sprintForced;
    private static class_1309 target;
    private static float targetTime;
    private static float time;
    private static int ambientMode;
    static class_243 eye;
    private static class_243 forward;
    private static class_243 right;
    private static class_243 up;
    private static double focal;
    private static int screenW;
    static int screenH;
    private static int hitArgb;
    
    static void update(final class_310 class_310, final float n) {
        final float n2 = (class_310.field_1755 != null && !(class_310.field_1755 instanceof class_408)) ? 0.0f : n;
        Visuals.time += n2;
        toggleSprint(class_310);
        FreeLook.update(class_310);
        Visuals.zoom += (((Module.ZOOM.enabled && class_310.field_1755 == null && GLFW.glfwGetKey(class_310.method_22683().method_4490(), 67) == 1) ? Module.ZOOM.get("Power") : 1.0f) - Visuals.zoom) * Math.min(1.0f, n2 * 14.0f);
        final boolean method_24828 = class_310.field_1724.method_24828();
        if (Module.JUMP_CIRCLES.enabled && Visuals.wasOnGround && !method_24828 && class_310.field_1724.method_18798().field_1351 > 0.0) {
            final class_243 method_24829 = class_310.field_1724.method_30950(partial(class_310));
            Visuals.circles.add(new Circle(new class_243(method_24829.field_1352, Math.floor(class_310.field_1724.field_6036 * 16.0) / 16.0 + 0.02, method_24829.field_1350)));
        }
        Visuals.wasOnGround = method_24828;
        final boolean wasAttacking = class_310.field_1755 == null && class_310.field_1690.field_1886.method_1434();
        final class_1297 field_1692 = class_310.field_1692;
        if (wasAttacking && !Visuals.wasAttacking && field_1692 instanceof class_1309) {
            final class_1309 class_311 = Visuals.target = (class_1309)field_1692;
            Visuals.targetTime = 4.0f;
            if (Module.HIT_PARTICLES.enabled) {
                burst(class_311);
            }
        }
        Visuals.wasAttacking = wasAttacking;
        Visuals.targetTime -= n2;
        if (Visuals.target != null && (Visuals.targetTime <= 0.0f || Visuals.target.method_31481() || !Visuals.target.method_5805())) {
            Visuals.target = null;
        }
        updateAmbient(class_310, n2);
        final float dt = n2;
        Visuals.circles.removeIf(circle -> {
            circle.age += dt;
            return circle.age > Module.JUMP_CIRCLES.get("Duration");
        });
        Visuals.particles.removeIf(particle -> {
            particle.velocity = particle.velocity.method_1031(0.0, -4.0f * dt, 0.0).method_1021(Math.max(0.0, 1.0 - dt * 1.5));
            particle.pos = particle.pos.method_1019(particle.velocity.method_1021(dt));
            particle.age += dt;
            return particle.age > particle.life;
        });
        Landing.update(class_310, dt);
        updateTrail(class_310);
    }
    
    private static void updateTrail(final class_310 class_310) {
        if (!Module.TRAILS.enabled) {
            Visuals.trail.clear();
            return;
        }
        final class_243 method_30950 = class_310.field_1724.method_30950(partial(class_310));
        Visuals.trail.removeIf(node -> Visuals.time - node.born > Module.TRAILS.get("Length"));
        if (!Visuals.trail.isEmpty()) {
            final double method_30951 = Visuals.trail.get(Visuals.trail.size() - 1).pos.method_1025(method_30950);
            if (method_30951 > 36.0) {
                Visuals.trail.clear();
            }
            else if (method_30951 < 0.09) {
                return;
            }
        }
        Visuals.trail.add(new Node(method_30950, Visuals.time));
        while (Visuals.trail.size() > 200) {
            Visuals.trail.remove(0);
        }
    }
    
    private static void trails(final class_310 class_310) {
        final Module trails = Module.TRAILS;
        if (!trails.enabled || Visuals.trail.isEmpty() || class_310.field_1690.method_31044().method_31034()) {
            return;
        }
        final float value = trails.get("Length");
        final double n = class_310.field_1724.method_17682();
        final class_243 method_30950 = class_310.field_1724.method_30950(partial(class_310));
        final ArrayList list = new ArrayList<Node>(Visuals.trail);
        list.add(new Node(method_30950, Visuals.time));
        final int n2 = 8;
        final int n3 = (list.size() - 1) * n2 + 1;
        final float[][] array = new float[n3][];
        final float[][] array2 = new float[n3][];
        final int[] array3 = new int[n3];
        final int[] array4 = new int[n3];
        for (int i = 0; i < n3; ++i) {
            final int min = Math.min(i / n2, list.size() - 2);
            final double n4 = (i - min * n2) / (double)n2;
            final Node node = (Node)list.get(Math.max(0, min - 1));
            final Node node2 = (Node)list.get(min);
            final Node node3 = (Node)list.get(min + 1);
            final Node node4 = (Node)list.get(Math.min(list.size() - 1, min + 2));
            final double n5 = n4 * n4;
            final double n6 = n5 * n4;
            final class_243 method_30951 = node.pos.method_1021(-0.5 * n6 + n5 - 0.5 * n4).method_1019(node2.pos.method_1021(1.5 * n6 - 2.5 * n5 + 1.0)).method_1019(node3.pos.method_1021(-1.5 * n6 + 2.0 * n5 + 0.5 * n4)).method_1019(node4.pos.method_1021(0.5 * n6 - 0.5 * n5));
            final double n7 = method_30951.field_1352 - method_30950.field_1352;
            final double n8 = method_30951.field_1350 - method_30950.field_1350;
            if (n7 * n7 + n8 * n8 >= 0.09) {
                final float max = Math.max(0.0f, 1.0f - (Visuals.time - (float)(node2.born + (node3.born - node2.born) * n4)) / value);
                final class_243 method_30952 = method_30951.method_1031(0.0, n * 0.28, 0.0);
                final class_243 method_30953 = method_30951.method_1031(0.0, n * 0.86, 0.0);
                final float[] array5 = behindPlayer(class_310, method_30952) ? null : project(method_30952);
                final float[] array6 = behindPlayer(class_310, method_30953) ? null : project(method_30953);
                if (array5 != null) {
                    if (array6 != null) {
                        final float nearFade = nearFade(array6);
                        final float px = px(0.018f * trails.get("Width"), array6, 1.5f);
                        array[i] = new float[] { array6[0], array6[1], px };
                        array2[i] = new float[] { array5[0], array5[1], px };
                        array3[i] = Draw.alpha(trails.color(), 0.45f * max * nearFade);
                        array4[i] = Draw.alpha(trails.color(), max * nearFade);
                    }
                }
            }
        }
        for (int j = 1; j < n3; ++j) {
            if (array[j - 1] != null && array[j] != null) {
                Fx.quad4(array2[j - 1], array[j - 1], array[j], array2[j], array3[j - 1], array3[j]);
            }
        }
        Fx.ribbon(array, array4, false);
        Fx.ribbon(array2, array4, false);
    }
    
    static boolean behindPlayer(final class_310 class_310, final class_243 class_311) {
        if (class_310.field_1690.method_31044().method_31034()) {
            return false;
        }
        final class_243 method_30950 = class_310.field_1724.method_30950(partial(class_310));
        final double[] array = { Visuals.eye.field_1352, Visuals.eye.field_1351, Visuals.eye.field_1350 };
        final double[] array2 = { class_311.field_1352 - array[0], class_311.field_1351 - array[1], class_311.field_1350 - array[2] };
        final double[] array3 = { method_30950.field_1352 - 0.3, method_30950.field_1351 + 0.05, method_30950.field_1350 - 0.3 };
        final double[] array4 = { method_30950.field_1352 + 0.3, method_30950.field_1351 + class_310.field_1724.method_17682(), method_30950.field_1350 + 0.3 };
        double max = 0.0;
        double min = 1.0;
        for (int i = 0; i < 3; ++i) {
            final double n = 1.0 / ((Math.abs(array2[i]) < 1.0E-7) ? 1.0E-7 : array2[i]);
            final double n2 = (array3[i] - array[i]) * n;
            final double n3 = (array4[i] - array[i]) * n;
            max = Math.max(max, Math.min(n2, n3));
            min = Math.min(min, Math.max(n2, n3));
        }
        return max <= min;
    }
    
    static float partial(final class_310 class_310) {
        return class_310.method_61966().method_60637(true);
    }
    
    private static void burst(final class_1309 class_1309) {
        final Module hit_PARTICLES = Module.HIT_PARTICLES;
        final class_243 method_1031 = class_1309.method_73189().method_1031(0.0, class_1309.method_17682() * 0.6, 0.0);
        for (int i = 0; i < (int)hit_PARTICLES.get("Count"); ++i) {
            final Particle particle = new Particle(method_1031, new class_243(Visuals.RANDOM.nextGaussian(), Visuals.RANDOM.nextGaussian() + 0.6, Visuals.RANDOM.nextGaussian()).method_1021((double)hit_PARTICLES.get("Speed")));
            particle.life = 0.7f + Visuals.RANDOM.nextFloat() * 0.6f;
            Visuals.particles.add(particle);
        }
        while (Visuals.particles.size() > 180) {
            Visuals.particles.remove(0);
        }
    }
    
    private static void updateAmbient(final class_310 class_310, final float n) {
        final Module custom_PARTICLES = Module.CUSTOM_PARTICLES;
        if (!custom_PARTICLES.enabled || custom_PARTICLES.mode() != Visuals.ambientMode) {
            Visuals.ambient.clear();
            Visuals.ambientMode = custom_PARTICLES.mode();
            if (!custom_PARTICLES.enabled) {
                return;
            }
        }
        final double n2 = custom_PARTICLES.get("Radius");
        final int n3 = (int)custom_PARTICLES.get("Count");
        final class_243 method_73189 = class_310.field_1724.method_73189();
        Visuals.ambient.removeIf(p -> {
            p.age += n;
            return p.age > p.life || p.pos.method_1025(method_73189) > n2 * n2 * 3.0;
        });
        while (Visuals.ambient.size() > n3) {
            Visuals.ambient.remove(Visuals.ambient.size() - 1);
        }
        while (Visuals.ambient.size() < n3) {
            final Particle particle = new Particle(method_73189.method_1031((Visuals.RANDOM.nextDouble() * 2.0 - 1.0) * n2, Visuals.RANDOM.nextDouble() * 6.0 - 1.0, (Visuals.RANDOM.nextDouble() * 2.0 - 1.0) * n2), new class_243(Visuals.RANDOM.nextGaussian() * 0.15, (Visuals.ambientMode == 0) ? -0.7 : ((Visuals.ambientMode == 2) ? 0.12 : 0.0), Visuals.RANDOM.nextGaussian() * 0.15));
            particle.life = 4.0f + Visuals.RANDOM.nextFloat() * 4.0f;
            Visuals.ambient.add(particle);
        }
        for (final Particle particle2 : Visuals.ambient) {
            if (n <= 0.0f) {
                break;
            }
            if (Visuals.ambientMode == 1) {
                particle2.velocity = particle2.velocity.method_1031(Visuals.RANDOM.nextGaussian() * n, Visuals.RANDOM.nextGaussian() * n * 0.6, Visuals.RANDOM.nextGaussian() * n).method_1021(1.0 - n * 0.5);
            }
            particle2.pos = particle2.pos.method_1019(particle2.velocity.method_1021((double)n));
        }
    }
    
    private static void camera(final class_310 class_310, final int screenW, final int screenH) {
        final class_4184 method_19418 = class_310.field_1773.method_19418();
        Visuals.eye = method_19418.method_71156();
        final double radians = Math.toRadians(method_19418.method_19330());
        final double radians2 = Math.toRadians(method_19418.method_19329());
        Visuals.forward = new class_243(-Math.sin(radians) * Math.cos(radians2), -Math.sin(radians2), Math.cos(radians) * Math.cos(radians2));
        Visuals.right = new class_243(-Math.cos(radians), 0.0, -Math.sin(radians));
        Visuals.up = Visuals.right.method_1036(Visuals.forward);
        try {
            if (Visuals.fovMethod == null) {
                (Visuals.fovMethod = class_757.class.getDeclaredMethod("method_3196", class_4184.class, Float.TYPE, Boolean.TYPE)).setAccessible(true);
            }
            Visuals.fov = (float)Visuals.fovMethod.invoke(class_310.field_1773, method_19418, partial(class_310), true);
            Visuals.magnify = (float)Math.max(1.0, Math.tan(Math.toRadians((float)class_310.field_1690.method_41808().method_41753()) / 2.0) / Math.tan(Math.toRadians(Visuals.fov) / 2.0));
        }
        catch (final ReflectiveOperationException ex) {
            Visuals.magnify = Visuals.zoom;
        }
        Visuals.focal = screenH / 2.0 / Math.tan(Math.toRadians(Visuals.fov) / 2.0);
        Visuals.screenW = screenW;
        Visuals.screenH = screenH;
    }
    
    static float[] project(final class_243 class_243) {
        final double n = class_243.field_1352 - Visuals.eye.field_1352;
        final double n2 = class_243.field_1351 - Visuals.eye.field_1351;
        final double n3 = class_243.field_1350 - Visuals.eye.field_1350;
        final double n4 = n * Visuals.forward.field_1352 + n2 * Visuals.forward.field_1351 + n3 * Visuals.forward.field_1350;
        if (n4 < 0.15) {
            return null;
        }
        final double n5 = Visuals.focal / n4;
        return new float[] { (float)(Visuals.screenW / 2.0 + (n * Visuals.right.field_1352 + n2 * Visuals.right.field_1351 + n3 * Visuals.right.field_1350) * n5 * (Module.ASPECT.enabled ? Module.ASPECT.get("Stretch") : 1.0f)), (float)(Visuals.screenH / 2.0 - (n * Visuals.up.field_1352 + n2 * Visuals.up.field_1351 + n3 * Visuals.up.field_1350) * n5), (float)n5 };
    }
    
    static float px(final float n, final float[] array, final float a) {
        return Math.max(a, Math.min(Visuals.screenH * 0.06f, n * array[2]));
    }
    
    private static float nearFade(final float[] array) {
        return Math.max(0.0f, Math.min(1.0f, ((float)(Visuals.focal / array[2]) - 0.6f) / 1.4f));
    }
    
    static boolean visible(final class_310 class_310, final class_243 class_311) {
        try {
            return class_310.field_1687.method_17742(new class_3959(Visuals.eye, class_311, class_3959.class_3960.field_17559, class_3959.class_242.field_1348, (class_1297)class_310.field_1724)).method_17783() == class_239.class_240.field_1333;
        }
        catch (final LinkageError linkageError) {
            return true;
        }
    }
    
    static class_243 onCircle(final class_243 class_243, final double n, final double n2) {
        return class_243.method_1031(Math.cos(n2) * n, 0.0, Math.sin(n2) * n);
    }
    
    private static void segment(final class_243 class_243, final class_243 class_244, final float n, final int n2) {
        final float[] project = project(class_243);
        final float[] project2 = project(class_244);
        if (project != null && project2 != null) {
            Fx.line(project[0], project[1], project2[0], project2[1], px(n, project, 1.2f), n2);
        }
    }
    
    static void ring(final class_243 class_243, final double n, final float n2, final int n3) {
        final class_310 method_1551 = class_310.method_1551();
        final int n4 = 128;
        final float[][] array = new float[n4][];
        final int[] array2 = new int[n4];
        for (int i = 0; i < n4; ++i) {
            final class_243 onCircle = onCircle(class_243, n, 6.283185307179586 * i / n4);
            final float[] array3 = (behindPlayer(method_1551, onCircle) || !visible(method_1551, onCircle)) ? null : project(onCircle);
            if (array3 != null) {
                array[i] = new float[] { array3[0], array3[1], px(n2, array3, Math.max(2.0f, Visuals.screenH / 450.0f)) };
                array2[i] = n3;
            }
        }
        Fx.ribbon(array, array2, true);
    }
    
    static void renderWorld(final class_310 class_310, final int n, final int n2) {
        camera(class_310, n, n2);
        jumpCircles();
        trails(class_310);
        if (class_310.field_1755 == null || class_310.field_1755 instanceof class_408) {
            hitParticles();
            customParticles();
        }
        Landing.render(class_310);
        Hat.render(class_310);
        targetEsp(class_310);
    }
    
    private static void jumpCircles() {
        final Module jump_CIRCLES = Module.JUMP_CIRCLES;
        final float n = jump_CIRCLES.get("Width") * 0.012f;
        for (final Circle circle : Visuals.circles) {
            final float min = Math.min(1.0f, circle.age / jump_CIRCLES.get("Duration"));
            final double n2 = jump_CIRCLES.get("Radius") * 0.55 + jump_CIRCLES.get("Radius") * 0.45 * (1.0 - Math.pow(1.0f - min, 3.0));
            if (jump_CIRCLES.mode() == 2) {
                final float[] project = project(circle.pos);
                for (int n3 = 0; project != null && n3 < 48; ++n3) {
                    final float[] project2 = project(onCircle(circle.pos, n2, 6.283185307179586 * n3 / 48.0));
                    final float[] project3 = project(onCircle(circle.pos, n2, 6.283185307179586 * (n3 + 1) / 48.0));
                    if (project2 != null && project3 != null) {
                        Fx.triangle(project, project2, project3, Draw.alpha(jump_CIRCLES.color(), 0.0f), Draw.alpha(jump_CIRCLES.color(), 0.45f * (1.0f - min)));
                    }
                }
            }
            ring(circle.pos, n2, n, Draw.alpha(jump_CIRCLES.color(), 1.0f - min));
            if (jump_CIRCLES.mode() == 1) {
                ring(circle.pos, n2 * 0.65, n, Draw.alpha(jump_CIRCLES.color(), 0.7f * (1.0f - min)));
            }
        }
    }
    
    private static void hitParticles() {
        final Module hit_PARTICLES = Module.HIT_PARTICLES;
        for (final Particle particle : Visuals.particles) {
            final float[] project = Extra.project(particle.pos);
            if (project != null) {
                final float px = px(0.045f * hit_PARTICLES.get("Size"), project, 1.5f);
                final float n = Math.max(0.0f, 1.0f - particle.age / particle.life) * nearFade(project);
                if (n <= 0.01f) {
                    continue;
                }
                final int alpha = Draw.alpha(hit_PARTICLES.color(), n);
                switch (hit_PARTICLES.mode()) {
                    case 1: {
                        Fx.star(project[0], project[1], px * 1.7f, particle.age * 4.0f, alpha);
                        continue;
                    }
                    case 2: {
                        Fx.heart(project[0], project[1], px * 1.5f, alpha);
                        continue;
                    }
                    case 3: {
                        segment(particle.pos.method_1020(particle.velocity.method_1021(0.1)), particle.pos, 0.025f * hit_PARTICLES.get("Size"), alpha);
                        continue;
                    }
                    default: {
                        Fx.orb(project[0], project[1], px, alpha);
                        continue;
                    }
                }
            }
        }
    }
    
    private static void customParticles() {
        final Module custom_PARTICLES = Module.CUSTOM_PARTICLES;
        for (final Particle particle : Visuals.ambient) {
            final float[] project = Extra.project(particle.pos);
            if (project != null && project[0] >= -50.0f && project[1] >= -50.0f && project[0] <= Visuals.screenW + 50 && project[1] <= Visuals.screenH + 50) {
                final float px = px(0.035f * custom_PARTICLES.get("Size"), project, 1.2f);
                float n = Math.max(0.0f, Math.min(1.0f, Math.min(particle.age, particle.life - particle.age))) * nearFade(project);
                if (n <= 0.01f) {
                    continue;
                }
                if (Visuals.ambientMode != 0) {
                    n *= 0.65f + 0.35f * (float)Math.sin(Visuals.time * 3.0f + particle.life * 10.0f);
                }
                if (Visuals.ambientMode == 2) {
                    Fx.star(project[0], project[1], px * 1.7f, 0.0, Draw.alpha(custom_PARTICLES.color(), n));
                }
                else {
                    Fx.orb(project[0], project[1], px, Draw.alpha(custom_PARTICLES.color(), n));
                }
            }
        }
    }
    
    private static void targetEsp(final class_310 class_310) {
        final Module target_ESP = Module.TARGET_ESP;
        if (target_ESP.enabled && Visuals.target != null && class_310.field_1724.method_6057((class_1297)Visuals.target)) {
            final class_243 method_30950 = Visuals.target.method_30950(partial(class_310));
            final double n = Visuals.target.method_17682();
            final double n2 = (Visuals.target.method_17681() * 0.9 + 0.15) * target_ESP.get("Size");
            final double n3 = Visuals.time * target_ESP.get("Speed");
            final int alpha = Draw.alpha(target_ESP.color(), Math.min(1.0f, Visuals.targetTime * 2.0f));
            switch (target_ESP.mode()) {
                case 0: {
                    orbit(method_30950, n, n2, n3, alpha);
                    break;
                }
                case 1: {
                    lightning(method_30950, n, n2, n3, alpha);
                    break;
                }
                case 2: {
                    scan(method_30950, n, n2, n3, alpha);
                    break;
                }
                default: {
                    square(method_30950.method_1031(0.0, n * 0.55, 0.0), target_ESP.get("Size"), n3, alpha);
                    break;
                }
            }
        }
    }
    
    static void hitColor(final class_310 class_310) {
        final Module hit_COLOR = Module.HIT_COLOR;
        int hitArgb = -1291911168;
        if (hit_COLOR.enabled) {
            hitArgb = (Math.round((1.0f - hit_COLOR.get("Strength")) * 255.0f) << 24 | (hit_COLOR.color() & 0xFFFFFF));
        }
        if (hitArgb != Visuals.hitArgb) {
            Visuals.hitArgb = hitArgb;
            try {
                final Field declaredField = class_4608.class.getDeclaredField("field_21013");
                declaredField.setAccessible(true);
                final class_1043 class_311 = (class_1043)declaredField.get(class_310.field_1773.method_22975());
                for (int i = 0; i < 8; ++i) {
                    for (int j = 0; j < 16; ++j) {
                        class_311.method_4525().method_61941(j, i, hitArgb);
                    }
                }
                class_311.method_4524();
            }
            catch (final ReflectiveOperationException obj) {
                System.err.println("[Cluster] hit color: " + String.valueOf(obj));
            }
        }
    }
    
    private static void orbit(final class_243 class_243, final double n, final double n2, final double n3, final int n4) {
        for (int i = 0; i < 3; ++i) {
            float[] array = null;
            for (int j = 0; j <= 56; ++j) {
                final double n5 = n3 * 3.0 + i * 3.141592653589793 * 2.0 / 3.0 - j * 0.045;
                final float[] project = project(onCircle(class_243.method_1031(0.0, n * 0.5 + Math.sin(n5 * 0.7 + i * 2) * n * 0.35, 0.0), n2, n5));
                final float n6 = 1.0f - j / 56.0f;
                if (project != null && array != null) {
                    Fx.arc(array[0], array[1], project[0], project[1], px(0.2f * n6 + 0.005f, project, 1.0f), Draw.alpha(n4, 0.16f * n6));
                    Fx.arc(array[0], array[1], project[0], project[1], px(0.08f * n6 + 0.005f, project, 1.0f), Draw.alpha(n4, n6));
                }
                if (project != null && j == 0) {
                    Fx.orb(project[0], project[1], px(0.11f, project, 2.0f), Draw.alpha(n4, 0.9f));
                    Fx.orb(project[0], project[1], px(0.045f, project, 1.0f), Draw.alpha(-1, Math.min(1.0f, Visuals.targetTime * 2.0f)));
                }
                array = project;
            }
        }
    }
    
    private static void lightning(final class_243 class_243, final double n, final double n2, final double n3, final int n4) {
        final Random random = new Random((long)(n3 * 9.0));
        for (int i = 0; i < 4; ++i) {
            final double n5 = random.nextDouble() * 3.141592653589793 * 2.0;
            final double n6 = n5 + 1.2 + random.nextDouble();
            final double n7 = random.nextDouble() * n;
            final double n8 = random.nextDouble() * n;
            final class_243[] array = new class_243[17];
            final double[] array2 = new double[17];
            final double[] array3 = new double[17];
            for (int j = 16; j > 1; j /= 2) {
                for (int k = j / 2; k < 16; k += j) {
                    array2[k] = (array2[k - j / 2] + array2[k + j / 2]) / 2.0 + (random.nextDouble() - 0.5) * j * 0.035;
                    array3[k] = (array3[k - j / 2] + array3[k + j / 2]) / 2.0 + (random.nextDouble() - 0.5) * j * 0.022;
                }
            }
            for (int l = 0; l <= 16; ++l) {
                final double n9 = l / 16.0;
                array[l] = onCircle(class_243.method_1031(0.0, n7 + (n8 - n7) * n9 + array2[l], 0.0), n2 + array3[l], n5 + (n6 - n5) * n9);
            }
            for (int n10 = 0; n10 < 16; ++n10) {
                bolt(array[n10], array[n10 + 1], 1.0f, n4);
            }
            class_243 class_244 = array[4 + random.nextInt(8)];
            for (int n11 = 0; n11 < 4; ++n11) {
                final class_243 method_1031 = class_244.method_1031((random.nextDouble() - 0.5) * 0.22, (random.nextDouble() - 0.5) * 0.22, (random.nextDouble() - 0.5) * 0.22);
                bolt(class_244, method_1031, 0.55f - n11 * 0.1f, n4);
                class_244 = method_1031;
            }
        }
    }
    
    private static void bolt(final class_243 class_243, final class_243 class_244, final float n, final int n2) {
        segment(class_243, class_244, 0.085f * n, Draw.alpha(n2, 0.18f));
        segment(class_243, class_244, 0.035f * n, Draw.alpha(n2, 0.75f));
        segment(class_243, class_244, 0.012f * n, Draw.alpha(-1, Math.min(1.0f, Visuals.targetTime * 2.0f)));
    }
    
    private static void scan(final class_243 class_243, final double n, final double n2, final double n3, final int n4) {
        final double n5 = 0.05859375 * n / 1.8;
        final double n6 = (Math.sin(n3 * 2.5) * 0.5 + 0.5) * 31.6 + 0.2;
        final double n7 = (Math.cos(n3 * 2.5) >= 0.0) ? -1.0 : 1.0;
        final double n8 = (n6 < 12.0) ? 4.0 : ((n6 < 24.0) ? 8.0 : 4.0);
        final double n9 = (n6 < 24.0) ? 2.0 : 4.0;
        final double radians = Math.toRadians((n6 < 24.0) ? ((double)Visuals.target.field_6283) : ((double)Visuals.target.field_6241));
        final double n10 = (n8 + 0.35) * n5;
        final double n11 = (n9 + 0.35) * n5;
        final class_243 class_244 = new class_243(Math.cos(radians), 0.0, Math.sin(radians));
        final class_243 class_245 = new class_243(-Math.sin(radians), 0.0, Math.cos(radians));
        final class_243 method_1031 = class_243.method_1031(0.0, n6 * n5, 0.0);
        final double n12 = Math.max(0.2, Math.min(31.8, n6 + n7 * 3.0)) * n5 - n6 * n5;
        final double[][] array = { { -1.0, 1.0 }, { 1.0, 1.0 }, { 1.0, -1.0 }, { -1.0, -1.0 } };
        for (int i = 0; i < 4; ++i) {
            final double[] array2 = array[i];
            final double[] array3 = array[(i + 1) % 4];
            final class_243 method_1032 = method_1031.method_1019(class_244.method_1021(array2[0] * n10)).method_1019(class_245.method_1021(array2[1] * n11));
            final class_243 method_1033 = method_1031.method_1019(class_244.method_1021(array3[0] * n10)).method_1019(class_245.method_1021(array3[1] * n11));
            final class_243 method_1034 = class_244.method_1021((array2[0] + array3[0]) / 2.0).method_1019(class_245.method_1021((array2[1] + array3[1]) / 2.0));
            final class_243 method_1035 = Visuals.eye.method_1020(method_1032);
            if (method_1035.field_1352 * method_1034.field_1352 + method_1035.field_1350 * method_1034.field_1350 > 0.0) {
                final float[] project = project(method_1032);
                final float[] project2 = project(method_1033);
                final float[] project3 = project(method_1032.method_1031(0.0, n12, 0.0));
                final float[] project4 = project(method_1033.method_1031(0.0, n12, 0.0));
                if (project != null && project2 != null) {
                    if (project3 != null && project4 != null) {
                        Fx.triangle(project, project2, project4, Draw.alpha(n4, 0.22f), Draw.alpha(n4, 0.22f));
                        Fx.triangle(project, project4, project3, Draw.alpha(n4, 0.22f), Draw.alpha(n4, 0.0f));
                    }
                    Fx.line(project[0], project[1], project2[0], project2[1], px(0.015f, project, 1.5f), n4);
                }
            }
        }
    }
    
    private static void square(final class_243 class_243, final float n, final double n2, final int n3) {
        final float[] project = project(class_243);
        if (project != null) {
            final float max = Math.max(14.0f, Math.min(Visuals.screenH * 0.35f, (float)(0.48 + Math.sin(n2 * 4.0) * 0.04) * n * project[2]));
            final double n4 = Math.sin(n2 * 1.3) * 3.141592653589793;
            final float n5 = (float)Math.cos(n4);
            final float n6 = (float)Math.sin(n4);
            final float n7 = max * 0.42f;
            final float max2 = Math.max(2.0f, max * 0.09f);
            for (int i = -1; i <= 1; i += 2) {
                for (int j = -1; j <= 1; j += 2) {
                    final float n8 = i * max;
                    final float n9 = j * max;
                    final float n10 = project[0] + n8 * n5 - n9 * n6;
                    final float n11 = project[1] + n8 * n6 + n9 * n5;
                    final float n12 = project[0] + (n8 - i * n7) * n5 - n9 * n6;
                    final float n13 = project[1] + (n8 - i * n7) * n6 + n9 * n5;
                    final float n14 = project[0] + n8 * n5 - (n9 - j * n7) * n6;
                    final float n15 = project[1] + n8 * n6 + (n9 - j * n7) * n5;
                    Fx.line(n10, n11, n12, n13, max2 * 2.6f, Draw.alpha(n3, 0.2f));
                    Fx.line(n10, n11, n14, n15, max2 * 2.6f, Draw.alpha(n3, 0.2f));
                    Fx.line(n10, n11, n12, n13, max2, n3);
                    Fx.line(n10, n11, n14, n15, max2, n3);
                }
            }
        }
    }
    
    static void renderHud(final class_310 class_310, final int n, final int n2, final float n3) {
        final Module crosshair = Module.CROSSHAIR;
        if (crosshair.enabled && class_310.field_1755 == null && class_310.field_1690.method_31044().method_31034()) {
            final float n4 = n / 2.0f;
            final float n5 = n2 / 2.0f;
            final float n6 = crosshair.get("Gap") * n3;
            final float n7 = crosshair.get("Length") * n3;
            final float a = crosshair.get("Thickness") * n3;
            if (crosshair.mode() == 1) {
                Fx.circle(n4, n5, a * 1.5f, crosshair.color());
            }
            else if (crosshair.mode() == 3) {
                final float n8 = (float)Math.max(1, Math.round(a));
                final boolean[] cells = CrosshairGrid.cells();
                final float n9 = (float)Math.round(n4 - n8 * 7.5f);
                final float n10 = (float)Math.round(n5 - n8 * 7.5f);
                for (int i = 0; i < 225; ++i) {
                    if (cells[i]) {
                        Fx.box(n9 + i % 15 * n8, n10 + i / 15 * n8, n8, n8, 0.0f, crosshair.color());
                    }
                }
            }
            else if (crosshair.mode() == 2) {
                final float n11 = n6 + n7 * 0.6f;
                Fx.outline(n4 - n11, n5 - n11, n11 * 2.0f, n11 * 2.0f, n11, a, crosshair.color());
            }
            else {
                Fx.box(n4 - a / 2.0f, n5 - n6 - n7, a, n7, a / 2.0f, crosshair.color());
                Fx.box(n4 - a / 2.0f, n5 + n6, a, n7, a / 2.0f, crosshair.color());
                Fx.box(n4 - n6 - n7, n5 - a / 2.0f, n7, a, a / 2.0f, crosshair.color());
                Fx.box(n4 + n6, n5 - a / 2.0f, n7, a, a / 2.0f, crosshair.color());
            }
        }
        Hud.render(class_310, n, n2, n3, Visuals.target);
    }
    
    private static void toggleSprint(final class_310 class_310) {
        final boolean sprintForced = Module.TOGGLE_SPRINT.enabled && class_310.field_1755 == null && !(boolean)class_310.field_1690.method_42450().method_41753();
        if (sprintForced) {
            class_310.field_1690.field_1867.method_23481(true);
        }
        else if (Visuals.sprintForced) {
            class_310.field_1690.field_1867.method_23481(false);
        }
        Visuals.sprintForced = sprintForced;
    }
    
    static {
        Visuals.fov = 70.0f;
        Visuals.zoom = 1.0f;
        RANDOM = new Random();
        Visuals.magnify = 1.0f;
        trail = new ArrayList<Node>();
        circles = new ArrayList<Circle>();
        particles = new ArrayList<Particle>();
        ambient = new ArrayList<Particle>();
        Visuals.ambientMode = -1;
        Visuals.hitArgb = -1291911168;
    }
    
    private static final class Circle
    {
        final class_243 pos;
        float age;
        
        Circle(final class_243 pos) {
            this.pos = pos;
        }
    }
    
    private static final class Node
    {
        final class_243 pos;
        final float born;
        
        Node(final class_243 pos, final float born) {
            this.pos = pos;
            this.born = born;
        }
    }
    
    private static final class Particle
    {
        class_243 pos;
        class_243 velocity;
        float age;
        float life;
        
        Particle(final class_243 pos, final class_243 velocity) {
            this.life = 1.1f;
            this.pos = pos;
            this.velocity = velocity;
        }
    }
}
