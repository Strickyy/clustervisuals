package dev.cluster;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

/** Sidebar with categories, module list in the middle, settings of the selected module on the right. */
final class ClickGui {
    private static final float W = 900.0f;
    private static final float H = 580.0f;
    private static final int WHITE = 0xFFF2F3F7;
    private static final int SOFT = 0xFFC3C6D2;
    private static final int GRAY = 0xFF7F8393;
    private static final int FIELD = 0xFF262835;
    private static final float LIST_X = 212.0f;
    private static final float LIST_W = 324.0f;
    private static final float PANEL_X = 552.0f;
    private static final float PANEL_W = 332.0f;
    /** Hue, saturation, brightness. */
    private static final float[][] PRESETS = {
        { 252, 0.65f, 1.0f }, { 212, 0.70f, 1.0f }, { 188, 0.72f, 0.95f }, { 148, 0.60f, 0.92f },
        { 42, 0.75f, 1.0f }, { 18, 0.70f, 1.0f }, { 338, 0.62f, 1.0f }, { 0, 0.0f, 0.86f } };
    private static final String[] PRESET_NAMES = { "Фиолет", "Синий", "Бирюза", "Мята", "Золото", "Закат", "Роза", "Серебро" };

    private static final Map<Module.Tab, Module> picked = new EnumMap<>(Module.Tab.class);
    private static Module.Tab tab = Module.Tab.VISUALS;
    private static Module shown;
    private static Setting dragging;
    private static boolean leftWasDown;
    private static boolean rightWasDown;
    private static boolean click;
    private static boolean rightClick;
    private static float appear;
    private static float panelIn;
    private static float tabY = -1.0f;
    private static float selectY = -1.0f;
    private static float x;
    private static float y;
    private static float dt;

    static void opened() {
        appear = 0.0f;
        panelIn = 0.0f;
        dragging = null;
        leftWasDown = true;
        rightWasDown = true;
    }

    private static boolean in(final float bx, final float by, final float bw, final float bh) {
        return x >= bx && x <= bx + bw && y >= by && y <= by + bh;
    }

    private static float ease(final float from, final float to, final float speed) {
        return from + (to - from) * Math.min(1.0f, dt * speed);
    }

    private static void centered(final String s, final float cx, final float cy, final float size, final int color) {
        Draw.text(s, cx - Draw.width(s, size) / 2.0f, cy, size, color);
    }

    private static void right(final String s, final float rx, final float cy, final float size, final int color) {
        Draw.text(s, rx - Draw.width(s, size), cy, size, color);
    }

    static void render(final class_310 mc, final int sw, final int sh, final float ui, final float delta) {
        dt = delta;
        appear = ease(appear, 1.0f, 12.0f);
        panelIn = ease(panelIn, 1.0f, 12.0f);
        final float scale = Math.min(ui, Math.min(sw / 940.0f, sh / 620.0f)) * (0.96f + 0.04f * appear);
        final float ox = (sw - W * scale) / 2.0f;
        final float oy = (sh - H * scale) / 2.0f;
        final float mx = (float) (mc.field_1729.method_1603() * sw / mc.method_22683().method_4480());
        final float my = (float) (mc.field_1729.method_1604() * sh / mc.method_22683().method_4507());
        x = (mx - ox) / scale;
        y = (my - oy) / scale;
        final long window = mc.method_22683().method_4490();
        final boolean left = GLFW.glfwGetMouseButton(window, 0) == 1;
        final boolean rightDown = GLFW.glfwGetMouseButton(window, 1) == 1;
        click = left && !leftWasDown;
        rightClick = rightDown && !rightWasDown;
        leftWasDown = left;
        rightWasDown = rightDown;
        if (!left) {
            dragging = null;
        }
        final int accent = Theme.accent();
        Fx.transform(ox, oy, scale, appear);
        Fx.shadow(0, 0, W, H, 22, 60, Draw.alpha(0xFF000000, 0.55f));
        Fx.shadow(0, 0, W, H, 22, 90, Draw.alpha(accent, 0.18f));
        Fx.box(0, 0, W, H, 22, 0xEE14151D, 0xF20F1016);
        sidebar(accent);
        Fx.outline(0, 0, W, H, 22, 1.2f, 0x26FFFFFF);
        if (tab == Module.Tab.THEME) {
            presets(accent);
        } else {
            list(accent);
        }
        final Module module = tab == Module.Tab.THEME ? Module.THEME : picked.get(tab);
        if (module != shown) {
            shown = module;
            panelIn = 0.0f;
            dragging = null;
        }
        if (module != null) {
            panel(module, accent, ox, oy, scale);
        }
        Fx.reset();
    }

    private static void sidebar(final int accent) {
        Fx.box(10, 10, 180, H - 20, 16, 0x8C1C1E29, 0x8C16171F);
        Draw.logo(26, 26, 36);
        Draw.text("Cluster", 72, 36, 18, WHITE);
        Draw.text("visuals", 72, 53, 12, accent);
        final float target = tabTop(tab);
        tabY = tabY < 0 ? target : ease(tabY, target, 18.0f);
        Fx.shadow(20, tabY, 160, 40, 12, 14, Draw.alpha(accent, 0.45f));
        Fx.box(20, tabY, 160, 40, 12, Theme.shade(accent, 0.1f), Theme.shade(accent, -0.25f));
        for (final Module.Tab t : Module.Tab.values()) {
            final float top = tabTop(t);
            final boolean hover = in(20, top, 160, 40);
            final int color = t == tab ? 0xFFFFFFFF : hover ? SOFT : GRAY;
            if (hover && t != tab) {
                Fx.box(20, top, 160, 40, 12, 0x14FFFFFF);
            }
            icon(t, 42, top + 20, color);
            Draw.text(t.title, 62, top + 20, 14, color);
            if (hover && click) {
                tab = t;
                selectY = -1.0f;
                click = false;
            }
        }
        Draw.text("Right Shift — закрыть", 28, H - 82, 11, GRAY);
    }

    private static float tabTop(final Module.Tab t) {
        return t == Module.Tab.THEME ? H - 62 : 86 + t.ordinal() * 46;
    }

    private static void icon(final Module.Tab t, final float cx, final float cy, final int color) {
        switch (t) {
            case VISUALS -> Fx.star(cx, cy, 5.5f, 0.0, color);
            case HUD -> {
                Fx.outline(cx - 8, cy - 6, 16, 12, 3, 1.5f, color);
                Fx.box(cx - 5, cy - 3, 6, 2, 1, color);
            }
            case UTILITIES -> {
                for (int i = 0; i < 3; ++i) {
                    Fx.box(cx - 8, cy - 6 + i * 5, 16, 2, 1, color);
                    Fx.circle(cx - 4 + (i * 5) % 11, cy - 5 + i * 5, 2.6f, color);
                }
            }
            default -> {
                Fx.outline(cx - 8, cy - 8, 16, 16, 8, 1.6f, color);
                Fx.circle(cx, cy, 3.5f, color);
            }
        }
    }

    private static void list(final int accent) {
        final List<Module> modules = new ArrayList<>();
        int enabled = 0;
        for (final Module m : Module.values()) {
            if (m.tab == tab) {
                modules.add(m);
                enabled += m.enabled ? 1 : 0;
            }
        }
        if (!modules.contains(picked.get(tab))) {
            picked.put(tab, modules.get(0));
        }
        Draw.text(tab.title, LIST_X + 4, 36, 21, WHITE);
        Draw.text("Включено " + enabled + " из " + modules.size(), LIST_X + 4, 59, 12, GRAY);
        final float step = 48.0f;
        final float top = 78.0f;
        final float target = top + modules.indexOf(picked.get(tab)) * step;
        selectY = selectY < 0 ? target : ease(selectY, target, 20.0f);
        for (int i = 0; i < modules.size(); ++i) {
            final Module m = modules.get(i);
            final float ry = top + i * step;
            final boolean hover = in(LIST_X, ry, LIST_W, 44);
            m.anim = ease(m.anim, m.enabled ? 1 : 0, 14.0f);
            m.hover = ease(m.hover, hover ? 1 : 0, 14.0f);
            Fx.box(LIST_X, ry, LIST_W, 44, 12, Theme.shade(0xFF1A1C26, 0.05f * m.hover));
            Fx.box(LIST_X, ry, LIST_W, 44, 12, Draw.alpha(accent, 0.16f * m.anim), Draw.alpha(accent, 0.05f * m.anim));
            Fx.box(LIST_X + 9, ry + 13, 3, 18, 1.5f, Draw.alpha(accent, 0.15f + 0.85f * m.anim));
            Draw.text(m.title, LIST_X + 22, ry + 15, 14.5f, m.enabled ? WHITE : SOFT);
            Draw.text(m.description, LIST_X + 22, ry + 31.5f, 11, GRAY);
            toggle(LIST_X + LIST_W - 46, ry + 13, m.anim, accent);
            if (hover && (click || rightClick)) {
                picked.put(tab, m);
                if (click && in(LIST_X + LIST_W - 58, ry, 58, 44)) {
                    m.enabled = !m.enabled;
                }
                click = false;
                rightClick = false;
            }
        }
        Fx.outline(LIST_X, selectY, LIST_W, 44, 12, 1.4f, Draw.alpha(accent, 0.85f));
    }

    private static void toggle(final float tx, final float ty, final float on, final int accent) {
        if (on > 0.01f) {
            Fx.shadow(tx, ty, 34, 18, 9, 9, Draw.alpha(accent, 0.55f * on));
        }
        Fx.box(tx, ty, 34, 18, 9, FIELD);
        Fx.box(tx, ty, 34, 18, 9, Draw.alpha(accent, on));
        Fx.circle(tx + 9 + 16 * on, ty + 9, 6.5f, on > 0.5f ? 0xFFFFFFFF : 0xFF8A8E9E);
    }

    private static void presets(final int accent) {
        Draw.text("Theme", LIST_X + 4, 36, 21, WHITE);
        Draw.text("Цвет всего клиента и звуки", LIST_X + 4, 59, 12, GRAY);
        final Module theme = Module.THEME;
        for (int i = 0; i < PRESETS.length; ++i) {
            final float px = LIST_X + (i % 2) * 166;
            final float py = 78 + (i / 2) * 62;
            final float[] p = PRESETS[i];
            final int color = Theme.hsv(p[0] / 360.0f, p[1], p[2]);
            final boolean active = Math.abs(theme.get("Hue") - p[0]) < 1 && Math.abs(theme.get("Saturation") - p[1]) < 0.011f;
            final boolean hover = in(px, py, 158, 54);
            Fx.box(px, py, 158, 54, 14, hover ? 0xFF222431 : 0xFF1A1C26);
            if (active) {
                Fx.shadow(px + 12, py + 12, 30, 30, 10, 14, Draw.alpha(color, 0.8f));
                Fx.outline(px, py, 158, 54, 14, 1.4f, color);
            }
            Fx.box(px + 12, py + 12, 30, 30, 10, Theme.shade(color, 0.2f), Theme.shade(color, -0.2f));
            Draw.text(PRESET_NAMES[i], px + 54, py + 27, 13.5f, active ? WHITE : SOFT);
            if (hover && click) {
                theme.setting("Hue").value = p[0];
                theme.setting("Saturation").value = p[1];
                theme.setting("Brightness").value = p[2];
            }
        }
    }

    private static void panel(final Module module, final int accent, final float ox, final float oy, final float scale) {
        Fx.box(PANEL_X, 12, PANEL_W, H - 24, 16, 0x991D1F2A, 0x99171821);
        Fx.outline(PANEL_X, 12, PANEL_W, H - 24, 16, 1.0f, 0x17FFFFFF);
        Fx.transform(ox + (1.0f - panelIn) * 14.0f * scale, oy, scale, appear * panelIn);
        final float left = PANEL_X + 18;
        final float rightEdge = PANEL_X + PANEL_W - 18;
        Draw.text(module.title, left, 38, 18, WHITE);
        Draw.text(module.description, left, 61, 11.5f, GRAY);
        if (module != Module.THEME) {
            toggle(rightEdge - 34, 29, module.anim, accent);
            if (click && in(rightEdge - 42, 22, 50, 32)) {
                module.enabled = !module.enabled;
            }
        }
        Fx.box(left, 80, PANEL_W - 36, 1, 0, 0x1FFFFFFF);
        if (module == Module.CROSSHAIR) {
            module.setting("Gap").hidden = module.mode() == 3;
            module.setting("Length").hidden = module.mode() == 3;
        }
        float ry = 92;
        boolean any = false;
        for (final Setting setting : module.settings) {
            if (setting.hidden) {
                continue;
            }
            any = true;
            Draw.text(setting.name, left, ry + 11, 13, SOFT);
            if (setting.options != null) {
                options(module, setting, left, ry + 22, PANEL_W - 36, accent);
            } else if (setting.color) {
                colors(setting, left, ry + 34, accent);
            } else {
                slider(setting, left, ry + 34, PANEL_W - 36, rightEdge, ry + 11, accent);
            }
            ry += 54;
        }
        if (module == Module.CROSSHAIR && module.mode() == 3) {
            editor(accent, ry + 4);
        }
        if (!any) {
            centered("Настроек нет", PANEL_X + PANEL_W / 2, 130, 13, GRAY);
        }
    }

    private static void options(final Module module, final Setting setting, final float ox, final float oy, final float w, final int accent) {
        final int n = setting.options.length;
        final float cell = w / n;
        Fx.box(ox, oy, w, 26, 9, FIELD);
        for (int i = 0; i < n; ++i) {
            final float cx = ox + i * cell;
            final boolean active = (int) setting.value == i;
            final boolean hover = in(cx, oy, cell, 26);
            if (active) {
                Fx.box(cx + 2, oy + 2, cell - 4, 22, 7, Theme.shade(accent, 0.08f), Theme.shade(accent, -0.18f));
            }
            centered(setting.options[i], cx + cell / 2, oy + 13, 12, active ? 0xFFFFFFFF : hover ? SOFT : GRAY);
            if (hover && click) {
                setting.value = i;
                if (module == Module.THEME && (setting.name.equals("Sound") || setting.name.equals("Sounds")) && Module.THEME.get("Sounds") < 1.0f) {
                    Sounds.toggle(true);
                }
            }
        }
    }

    private static void colors(final Setting setting, final float ox, final float cy, final int accent) {
        for (int i = 0; i <= Setting.COLORS.length; ++i) {
            final float cx = ox + 11 + i * 34;
            if (click && in(cx - 13, cy - 13, 26, 26)) {
                setting.value = i;
            }
            if ((int) setting.value == i) {
                Fx.outline(cx - 13, cy - 13, 26, 26, 13, 1.6f, 0xFFFFFFFF);
            }
            Fx.circle(cx, cy, 9, i == 0 ? accent : Setting.COLORS[i - 1]);
            if (i == 0) {
                centered("T", cx, cy, 11, 0xFFFFFFFF);
            }
        }
    }

    private static void slider(final Setting setting, final float sx, final float cy, final float w, final float rightEdge, final float labelY, final int accent) {
        if (click && in(sx - 8, cy - 11, w + 16, 22)) {
            dragging = setting;
        }
        if (dragging == setting) {
            setting.set(setting.min + Math.max(0, Math.min(1, (x - sx) / w)) * (setting.max - setting.min));
        }
        final float t = Math.max(0, Math.min(1, (setting.value - setting.min) / (setting.max - setting.min)));
        right(setting.label(), rightEdge, labelY, 12.5f, WHITE);
        if (setting.name.equals("Hue")) {
            final float cell = w / 60;
            for (int i = 0; i < 60; ++i) {
                Fx.box(sx + i * cell, cy - 3, cell + 0.8f, 6, i == 0 || i == 59 ? 3 : 0, Theme.hsv(i / 60.0f, 0.7f, 1.0f));
            }
        } else {
            Fx.box(sx, cy - 3, w, 6, 3, FIELD);
            Fx.box(sx, cy - 3, Math.max(6, w * t), 6, 3, Theme.shade(accent, -0.15f), accent);
        }
        Fx.shadow(sx + w * t - 7, cy - 7, 14, 14, 7, 8, Draw.alpha(accent, 0.8f));
        Fx.circle(sx + w * t, cy, dragging == setting ? 8 : 7, 0xFFFFFFFF);
    }

    private static void editor(final int accent, final float top) {
        final float cell = 12.0f;
        final float left = PANEL_X + (PANEL_W - cell * 15) / 2;
        final boolean[] cells = CrosshairGrid.cells();
        for (int i = 0; i < 225; ++i) {
            final float cx = left + i % 15 * cell;
            final float cy = top + i / 15 * cell;
            if (in(cx, cy, cell - 0.01f, cell - 0.01f) && (leftWasDown || rightWasDown) && dragging == null && cells[i] != leftWasDown) {
                cells[i] = leftWasDown;
                CrosshairGrid.save();
            }
            Fx.box(cx + 0.5f, cy + 0.5f, cell - 1, cell - 1, 2, cells[i] ? accent : (i % 15 == 7 || i / 15 == 7) ? 0xFF303342 : FIELD);
        }
        final float by = top + cell * 15 + 10;
        Draw.text("ЛКМ — рисовать, ПКМ — стирать", left - 34, by + 13, 11.5f, GRAY);
        Fx.box(left + 156, by, 70, 26, 9, FIELD);
        centered("Очистить", left + 191, by + 13, 12, WHITE);
        if (click && in(left + 156, by, 70, 26)) {
            Arrays.fill(cells, false);
            CrosshairGrid.save();
        }
    }
}
