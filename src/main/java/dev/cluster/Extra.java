package dev.cluster;

import java.util.HashMap;
import org.lwjgl.glfw.GLFW;
import java.util.regex.Matcher;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_1304;
import net.minecraft.class_243;
import java.util.Iterator;
import org.joml.Quaternionfc;
import org.joml.Quaternionf;
import net.minecraft.class_1268;
import net.minecraft.class_4587;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.class_276;
import org.lwjgl.opengl.GL33C;
import net.minecraft.class_10868;
import net.minecraft.class_437;
import net.minecraft.class_408;
import net.minecraft.class_310;
import java.util.Arrays;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.List;

public final class Extra
{
    private static final int WHITE = -986891;
    private static final int GRAY = -6645083;
    private static boolean[] lastEnabled;
    private static final List<Toast> toasts;
    private static long itemsDrawnAt;
    private static long worldAt;
    private static int worldFbo;
    private static float[] grab;
    private static Module popup;
    private static float popX;
    private static float popY;
    private static float popW;
    private static float popH;
    private static Setting sliding;
    private static boolean leftWas;
    private static boolean rightWas;
    private static boolean blockDrag;
    private static final Map<String, Integer> effectIcons;
    private static final Pattern EFFECT;
    
    static void load() {
        append(Module.HIT_COLOR, Setting.modes("On armor", "On", "Off"));
        append(Module.THEME, Setting.modes("Sounds", "On", "Off"));
        append(Module.THEME, Setting.modes("Sound", "Низкий", "Средний", "Высокий"));
        Module.THEME.setting("Sound").value = 1.0f;
        append(Module.THEME, Setting.slider("Volume", 0.8f, 0.1f, 1.0f, 0.05f));
        append(Module.ARMOR_HUD, Setting.modes("Snap", "Hotbar", "Free"));
        Module.TRAILS.settings[0] = Setting.modes("Mode", "Ribbon");
        Module.TRAILS.settings[0].hidden = true;
        Module.CUSTOM_HAND.settings = new Setting[] { Setting.slider("Size", 1.0f, 0.2f, 2.5f, 0.05f), Setting.slider("X", 0.0f, -3.0f, 3.0f, 0.01f), Setting.slider("Y", 0.0f, -2.0f, 2.0f, 0.01f), Setting.slider("Left Size", 1.0f, 0.2f, 2.5f, 0.05f), Setting.slider("Left X", 0.0f, -3.0f, 3.0f, 0.01f), Setting.slider("Left Y", 0.0f, -2.0f, 2.0f, 0.01f), Setting.modes("\u0421\u0431\u0440\u043e\u0441", "\u2014", "\u0421\u0431\u0440\u043e\u0441\u0438\u0442\u044c") };
        Config.load();
    }
    
    private static void append(final Module module, final Setting setting) {
        final Setting[] settings = Arrays.copyOf(module.settings, module.settings.length + 1);
        settings[settings.length - 1] = setting;
        module.settings = settings;
    }
    
    private static boolean hudAllowed(final class_310 class_310) {
        final class_437 field_1755 = class_310.field_1755;
        return field_1755 == null || field_1755 instanceof class_408 || field_1755 instanceof ClickGuiScreen;
    }
    
    static void renderHud(final class_310 class_310, final int n, final int n2, final float n3) {
        if (Module.CUSTOM_HAND.setting("\u0421\u0431\u0440\u043e\u0441").value == 1.0f) {
            for (final Setting setting : Module.CUSTOM_HAND.settings) {
                setting.value = (setting.name.endsWith("Size") ? 1.0f : 0.0f);
            }
            Config.save();
        }
        watchToggles();
        if (!(class_310.field_1755 instanceof class_408)) {
            Extra.popup = null;
            Extra.sliding = null;
            Extra.grab = null;
        }
        if (hudAllowed(class_310)) {
            Extra.blockDrag = overPopup(class_310, n, n2);
            Visuals.renderHud(class_310, n, n2, n3);
            if (class_310.field_1755 instanceof class_408) {
                popup(class_310, n, n2, n3);
            }
        }
        toasts(n, n2, n3);
    }
    
    static void drag(final class_310 class_310, final int n, final int n2, final boolean b) {
        Hud.drag(class_310, n, n2, b && !Extra.blockDrag);
    }
    
    public static void renderWorldLayer() {
        final class_310 method_1551 = class_310.method_1551();
        if (method_1551.field_1687 != null && method_1551.field_1724 != null) {
            final class_276 method_1552 = method_1551.method_1522();
            if (method_1552 != null) {
                final GpuTexture method_1553 = method_1552.method_30277();
                if (method_1553 instanceof final class_10868 class_10868) {
                    Extra.worldAt = System.currentTimeMillis();
                    if (!method_1551.field_1690.field_1842) {
                        final int method_1554 = method_1551.method_22683().method_4489();
                        final int method_1555 = method_1551.method_22683().method_4506();
                        if (method_1554 > 0 && method_1555 > 0) {
                            final GlState glState = new GlState();
                            try {
                                if (Extra.worldFbo == 0) {
                                    Extra.worldFbo = GL33C.glGenFramebuffers();
                                }
                                GL33C.glBindFramebuffer(36160, Extra.worldFbo);
                                GL33C.glFramebufferTexture2D(36160, 36064, 3553, class_10868.method_68427(), 0);
                                GL33C.glViewport(0, 0, method_1554, method_1555);
                                GL33C.glColorMask(true, true, true, true);
                                GL33C.glDisable(3089);
                                Fx.reset();
                                Visuals.renderWorld(method_1551, method_1554, method_1555);
                                Fx.flush(method_1554, method_1555);
                            }
                            finally {
                                glState.restore();
                            }
                        }
                    }
                }
            }
        }
    }
    
    static void renderWorld(final class_310 class_310, final int n, final int n2) {
        if (System.currentTimeMillis() - Extra.worldAt > 500L && hudAllowed(class_310)) {
            Visuals.renderWorld(class_310, n, n2);
        }
    }
    
    public static boolean pushHand(final class_4587 class_4587, final class_1268 class_4588) {
        final Module custom_HAND = Module.CUSTOM_HAND;
        if (!custom_HAND.enabled) {
            return false;
        }
        final boolean b = class_4588 != class_1268.field_5808;
        final String s = b ? "Left " : "";
        final float n = b ? -1.0f : 1.0f;
        final float n2 = custom_HAND.enabled ? custom_HAND.get(s + "Size") : 1.0f;
        final float n3 = custom_HAND.enabled ? custom_HAND.get(s + "X") : 0.0f;
        final float n4 = custom_HAND.enabled ? custom_HAND.get(s + "Y") : 0.0f;
        class_4587.method_22903();
        class_4587.method_46416(n * 0.56f + n3, -0.52f + n4, -0.72f);
        class_4587.method_22905(n2, n2, n2);
        class_4587.method_46416(-n * 0.56f, 0.52f, 0.72f);
        return true;
    }
    
    private static float[] handCircle(final boolean b, final int n, final int n2) {
        final Module custom_HAND = Module.CUSTOM_HAND;
        final String s = b ? "Left " : "";
        final float value = custom_HAND.get(s + "Size");
        final float n3 = (b ? -1.0f : 1.0f) * (0.56f + 0.07f * value) + custom_HAND.get(s + "X");
        final float n4 = -0.52f + 0.2f * value + custom_HAND.get(s + "Y");
        final float n5 = 0.714f * n2 / Math.max(0.35f, 0.72f - 0.07f * value);
        return new float[] { Math.max(30.0f, Math.min(n - 30.0f, n / 2.0f + n3 * n5)), Math.max(30.0f, Math.min(n2 - 30.0f, n2 / 2.0f - n4 * n5)), Math.max(n2 * 0.03f, Math.min(n2 * 0.3f, 0.16f * value * n5)), n5 };
    }
    
    private static int handAt(final float n, final float n2, final int n3, final int n4) {
        final float[] handCircle = handCircle(false, n3, n4);
        final float[] handCircle2 = handCircle(true, n3, n4);
        final double hypot = Math.hypot(n - handCircle[0], n2 - handCircle[1]);
        final double hypot2 = Math.hypot(n - handCircle2[0], n2 - handCircle2[1]);
        if (HandOutline.ready()) {
            return HandOutline.hit(n, n2) ? ((hypot <= hypot2) ? 0 : 1) : -1;
        }
        return (hypot <= handCircle[2]) ? 0 : ((hypot2 <= handCircle2[2]) ? 1 : -1);
    }
    
    public static boolean scroll(final double n) {
        final class_310 method_1551 = class_310.method_1551();
        final Module custom_HAND = Module.CUSTOM_HAND;
        if (method_1551.field_1755 instanceof class_408 && custom_HAND.enabled && n != 0.0) {
            final int method_1552 = method_1551.method_22683().method_4489();
            final int method_1553 = method_1551.method_22683().method_4506();
            final int hand = handAt(mouseX(method_1551, method_1552), mouseY(method_1551, method_1553), method_1552, method_1553);
            if (hand >= 0 && !overPopup(method_1551, method_1552, method_1553)) {
                final Setting setting = custom_HAND.setting((hand == 1) ? "Left Size" : "Size");
                setting.set(setting.value + ((n > 0.0) ? 0.05f : -0.05f));
                Config.save();
                return true;
            }
        }
        return false;
    }
    
    private static void hand(final class_310 class_310, final int n, final int n2, final float n3, final float n4, final float n5, final boolean b, final boolean b2) {
        final Module custom_HAND = Module.CUSTOM_HAND;
        boolean b3 = Extra.popup != null && in(n4, n5, Extra.popX, Extra.popY, Extra.popW, Extra.popH);
        for (final float[] array : Hud.bounds.values()) {
            b3 |= in(n4, n5, array[0], array[1], array[2], array[3]);
        }
        if (!b && Extra.grab != null) {
            Extra.grab = null;
            Config.save();
        }
        if (!custom_HAND.enabled) {
            return;
        }
        if (b2 && !b3 && Extra.grab == null) {
            final int hand = handAt(n4, n5, n, n2);
            if (hand >= 0) {
                final String s = (hand == 1) ? "Left " : "";
                Extra.grab = new float[] { n4, n5, custom_HAND.get(s + "X"), custom_HAND.get(s + "Y"), (float)hand };
            }
        }
        if (Extra.grab != null) {
            final String s2 = (Extra.grab[4] == 1.0f) ? "Left " : "";
            final float n6 = handCircle(Extra.grab[4] == 1.0f, n, n2)[3];
            custom_HAND.setting(s2 + "X").set(Extra.grab[2] + (n4 - Extra.grab[0]) / n6);
            custom_HAND.setting(s2 + "Y").set(Extra.grab[3] - (n5 - Extra.grab[1]) / n6);
        }
    }
    
    static float[] project(final class_243 class_243) {
        return (float[])(Visuals.visible(class_310.method_1551(), class_243) ? Visuals.project(class_243) : null);
    }
    
    private static float[] rect(final Module module, final float n, final float n2, final int n3, final int n4) {
        return new float[] { Math.max(0.0f, Math.min(n3 - n, module.get("PosX") * n3 - n / 2.0f)), Math.max(0.0f, Math.min(n4 - n2, module.get("PosY") * n4 - n2 / 2.0f)), n, n2 };
    }
    
    static float[] armorRect(final class_310 class_310, final int n, final int n2) {
        final Module armor_HUD = Module.ARMOR_HUD;
        final float n3 = n / (float)Math.max(1, class_310.method_22683().method_4486());
        final float n4 = n3 * armor_HUD.get("Scale");
        final float n5 = 80.0f * n4 + 2.0f * n4;
        final float n6 = 22.0f * n4;
        return new float[] { Math.max(0.0f, Math.min(n - n5, (armor_HUD.get("Snap") == 0.0f) ? (n / 2.0f + 97.0f * n3) : (armor_HUD.get("PosX") * n - n5 / 2.0f))), Math.max(0.0f, Math.min(n2 - n6, (armor_HUD.get("Snap") == 0.0f) ? (n2 - n6) : (armor_HUD.get("PosY") * n2 - n6 / 2.0f))), n5, n6 };
    }
    
    private static boolean hasArmor(final class_310 class_310) {
        final class_1304[] slots = slots();
        for (int length = slots.length, i = 0; i < length; ++i) {
            if (!class_310.field_1724.method_6118(slots[i]).method_7960()) {
                return true;
            }
        }
        return class_310.field_1755 instanceof class_408;
    }
    
    private static float hudScale(final int n) {
        return Math.max(0.6f, n / 900.0f);
    }
    
    public static void drawItems(final class_332 class_332) {
        final class_310 method_1551 = class_310.method_1551();
        Extra.itemsDrawnAt = System.currentTimeMillis();
        if (method_1551.field_1724 != null && !method_1551.field_1690.field_1842 && hudAllowed(method_1551)) {
            final int method_1552 = method_1551.method_22683().method_4489();
            final int method_1553 = method_1551.method_22683().method_4506();
            final int method_1554 = method_1551.method_22683().method_4486();
            if (method_1552 > 0 && method_1554 > 0) {
                final float n = method_1552 / (float)method_1554;
                class_332.method_51448().pushMatrix();
                class_332.method_51448().scale(1.0f / n, 1.0f / n);
                final Module inventory_HUD = Module.INVENTORY_HUD;
                if (inventory_HUD.enabled) {
                    final float n2 = hudScale(method_1553) * inventory_HUD.get("Scale");
                    final float n3 = 34.0f * n2;
                    final float[] rect = rect(inventory_HUD, n3 * 9.0f + 12.0f * n2, n3 * 3.0f + 32.0f * n2, method_1552, method_1553);
                    background(class_332, rect, 14.0f * n2, inventory_HUD);
                    for (int i = 0; i < 27; ++i) {
                        final float n4 = rect[0] + 6.0f * n2 + i % 9 * n3;
                        final float n5 = rect[1] + 26.0f * n2 + i / 9 * n3;
                        round(class_332, n4 + n2, n5 + n2, n3 - 2.0f * n2, n3 - 2.0f * n2, 6.0f * n2, 486539263);
                        item(class_332, method_1551.field_1724.method_31548().method_5438(i + 9), n4 + 3.0f * n2, n5 + 3.0f * n2, 28.0f * n2);
                    }
                }
                final Module armor_HUD = Module.ARMOR_HUD;
                if (armor_HUD.enabled && hasArmor(method_1551)) {
                    final float[] armorRect = armorRect(method_1551, method_1552, method_1553);
                    final float n6 = armorRect[3] / 22.0f;
                    background(class_332, armorRect, 4.0f * n6, armor_HUD);
                    final class_1304[] slots = slots();
                    for (int j = 0; j < 4; ++j) {
                        final float n7 = armorRect[0] + n6 + j * 20.0f * n6;
                        round(class_332, n7 + n6, armorRect[1] + 2.0f * n6, 18.0f * n6, 18.0f * n6, 3.0f * n6, 486539263);
                        item(class_332, method_1551.field_1724.method_6118(slots[j]), n7 + 2.0f * n6, armorRect[1] + 3.0f * n6, 16.0f * n6);
                    }
                }
                class_332.method_51448().popMatrix();
            }
        }
    }
    
    private static class_1304[] slots() {
        return new class_1304[] { class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166 };
    }
    
    private static void item(final class_332 class_332, final class_1799 class_333, final float n, final float n2, final float n3) {
        if (!class_333.method_7960()) {
            class_332.method_51448().pushMatrix();
            class_332.method_51448().translate(n, n2);
            class_332.method_51448().scale(n3 / 16.0f, n3 / 16.0f);
            class_332.method_51427(class_333, 0, 0);
            class_332.method_51448().popMatrix();
        }
    }
    
    private static void background(final class_332 class_332, final float[] array, final float n, final Module module) {
        final int round = Math.round(235.0f * Math.max(0.0f, Math.min(1.0f, module.get("Opacity"))));
        round(class_332, array[0], array[1], array[2], array[3], n * 0.7f, round << 24 | 0x14161C);
        class_332.method_25294(Math.round(array[0] + n), Math.round(array[1]), Math.round(array[0] + array[2] - n), Math.round(array[1]) + 2, (module.color() & 0xFFFFFF) | round << 24);
    }
    
    private static void round(final class_332 class_332, final float a, final float a2, final float a3, final float a4, final float a5, final int n) {
        final int round = Math.round(a);
        final int round2 = Math.round(a2);
        final int round3 = Math.round(a3);
        final int round4 = Math.round(a4);
        final int min = Math.min(Math.round(a5), Math.min(round3, round4) / 2);
        for (int i = 0; i < min; ++i) {
            final double n2 = min - i - 0.5;
            final int n3 = (int)Math.round(min - Math.sqrt(Math.max(0.0, min * min - n2 * n2)));
            class_332.method_25294(round + n3, round2 + i, round + round3 - n3, round2 + i + 1, n);
            class_332.method_25294(round + n3, round2 + round4 - i - 1, round + round3 - n3, round2 + round4 - i, n);
        }
        class_332.method_25294(round, round2 + min, round + round3, round2 + round4 - min, n);
    }
    
    private static boolean itemsHooked() {
        return System.currentTimeMillis() - Extra.itemsDrawnAt < 1000L;
    }
    
    private static void number(final String s, final float n, final float n2, final float n3) {
        final float n4 = n - Draw.width(s, n3);
        final float max = Math.max(1.0f, n3 / 11.0f);
        Draw.text(s, n4 + max, n2 + max, n3, -536870912);
        Draw.text(s, n4, n2, n3, -1);
    }
    
    private static void durability(final class_1799 class_1799, final float n, final float n2, final float n3, final float n4) {
        if (class_1799.method_7963() && class_1799.method_7919() > 0) {
            final float n5 = 1.0f - class_1799.method_7919() / (float)class_1799.method_7936();
            final int n6 = (n5 > 0.5f) ? -12723049 : ((n5 > 0.2f) ? -19641 : -41613);
            Fx.box(n, n2, n3, 3.0f * n4, 1.5f * n4, -805306368);
            Fx.box(n, n2, n3 * n5, 3.0f * n4, 1.5f * n4, n6);
        }
    }
    
    static void inventory(final class_310 class_310, final int n, final int n2, final float n3) {
        final Module inventory_HUD = Module.INVENTORY_HUD;
        if (inventory_HUD.enabled) {
            if (!itemsHooked()) {
                Hud.inventory(class_310, n, n2, n3);
            }
            else {
                final float n4 = n3 * inventory_HUD.get("Scale");
                final float n5 = 34.0f * n4;
                final float[] place = Hud.place(inventory_HUD, n5 * 9.0f + 12.0f * n4, n5 * 3.0f + 32.0f * n4, n, n2);
                Draw.text("\u0418\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c", place[0] + 10.0f * n4, place[1] + 13.0f * n4, 13.0f * n4, -986891);
                Fx.box(place[0] + 8.0f * n4, place[1] + 22.0f * n4, place[2] - 16.0f * n4, n4, 0.0f, Draw.alpha(inventory_HUD.color(), 0.5f));
                Fx.outline(place[0], place[1], place[2], place[3], 8.0f * n4, 1.0f, 587202559);
                for (int i = 0; i < 27; ++i) {
                    final class_1799 method_5438 = class_310.field_1724.method_31548().method_5438(i + 9);
                    if (!method_5438.method_7960()) {
                        final float n6 = place[0] + 6.0f * n4 + i % 9 * n5;
                        final float n7 = place[1] + 26.0f * n4 + i / 9 * n5;
                        durability(method_5438, n6 + 6.0f * n4, n7 + 29.0f * n4, n5 - 12.0f * n4, n4);
                        if (method_5438.method_7947() > 1) {
                            number(String.valueOf(method_5438.method_7947()), n6 + n5 - 2.0f * n4, n7 + 26.0f * n4, 14.0f * n4);
                        }
                    }
                }
            }
        }
    }
    
    static void armor(final class_310 class_310, final int n, final int n2, final float n3) {
        final Module armor_HUD = Module.ARMOR_HUD;
        if (armor_HUD.enabled && hasArmor(class_310)) {
            if (!itemsHooked()) {
                Hud.armor(class_310, n, n2, n3);
                return;
            }
            final float[] armorRect = armorRect(class_310, n, n2);
            Hud.bounds.put(armor_HUD, armorRect);
            final float n4 = armorRect[3] / 22.0f;
            final class_1304[] slots = slots();
            for (int i = 0; i < 4; ++i) {
                final class_1799 method_6118 = class_310.field_1724.method_6118(slots[i]);
                if (!method_6118.method_7960()) {
                    durability(method_6118, armorRect[0] + 3.0f * n4 + i * 20.0f * n4, armorRect[1] + 18.0f * n4, 16.0f * n4, 0.6f * n4);
                }
            }
        }
    }
    
    static void potions(final class_310 class_310, final int n, final int n2, final float n3, final boolean b) {
        final Module potions = Module.POTIONS;
        if (!potions.enabled) {
            return;
        }
        final float n4 = n3 * potions.get("Scale");
        final ArrayList list = new ArrayList(class_310.field_1724.method_6026());
        final boolean empty = list.isEmpty();
        if (empty && !b) {
            return;
        }
        final float n5 = 40.0f * n4;
        float max = 170.0f * n4;
        final Iterator iterator = list.iterator();
        while (iterator.hasNext()) {
            max = Math.max(max, Draw.width(name((class_1293)iterator.next()), 14.0f * n4) + 58.0f * n4);
        }
        final int n6 = empty ? 1 : list.size();
        final float[] place = Hud.place(potions, max, 26.0f * n4 + n6 * n5, n, n2);
        final float n7 = place[0];
        final float n8 = place[1];
        Draw.panel(n7, n8, place[2], place[3], 11.0f * n4, potions);
        Draw.text("\u042d\u0444\u0444\u0435\u043a\u0442\u044b", n7 + 10.0f * n4, n8 + 14.0f * n4, 13.0f * n4, -986891);
        Fx.box(n7 + 8.0f * n4, n8 + 25.0f * n4, max - 16.0f * n4, n4, 0.0f, Draw.alpha(potions.color(), 0.5f));
        for (int i = 0; i < n6; ++i) {
            final float n9 = n8 + 26.0f * n4 + i * n5;
            Fx.box(n7 + 7.0f * n4, n9 + 5.0f * n4, 30.0f * n4, 30.0f * n4, 7.0f * n4, 486539263);
            if (empty) {
                Draw.text("\u041d\u0435\u0442 \u044d\u0444\u0444\u0435\u043a\u0442\u043e\u0432", n7 + 46.0f * n4, n9 + 20.0f * n4, 13.0f * n4, -6645083);
            }
            else {
                final class_1293 class_311 = (class_1293)list.get(i);
                final int icon = icon(class_311);
                if (icon > 0) {
                    final float n10 = n7 + 10.0f * n4;
                    final float n11 = n9 + 8.0f * n4;
                    final float n12 = 24.0f * n4;
                    Draw.image(icon, n10, n11, n12, n12, n10, n11, n12, n12, -1);
                }
                final int n13 = class_311.method_5584() / 20;
                final String s = class_311.method_48559() ? "\u221e" : (n13 / 60 + ":" + String.format("%02d", n13 % 60));
                Draw.text(name(class_311), n7 + 45.0f * n4, n9 + 13.0f * n4, 14.0f * n4, -986891);
                Draw.text(s, n7 + 45.0f * n4, n9 + 29.0f * n4, 12.0f * n4, (!class_311.method_48559() && n13 <= 10) ? -41613 : -6645083);
            }
        }
    }
    
    private static String name(final class_1293 class_1293) {
        final String string = ((class_1291)class_1293.method_5579().comp_349()).method_5560().getString();
        return (class_1293.method_5578() > 0) ? (string + " " + (class_1293.method_5578() + 1)) : string;
    }
    
    private static int icon(final class_1293 class_1293) {
        final Matcher matcher = Extra.EFFECT.matcher(((class_1291)class_1293.method_5579().comp_349()).method_5560().toString());
        return matcher.find() ? Extra.effectIcons.computeIfAbsent(matcher.group(1), s -> Icons.loadTexture("textures/mob_effect/" + s + ".png")) : -1;
    }
    
    private static float mouseX(final class_310 class_310, final int n) {
        return (float)(class_310.field_1729.method_1603() * n / class_310.method_22683().method_4480());
    }
    
    private static float mouseY(final class_310 class_310, final int n) {
        return (float)(class_310.field_1729.method_1604() * n / class_310.method_22683().method_4507());
    }
    
    private static boolean in(final float n, final float n2, final float n3, final float n4, final float n5, final float n6) {
        return n >= n3 && n <= n3 + n5 && n2 >= n4 && n2 <= n4 + n6;
    }
    
    private static boolean overPopup(final class_310 class_310, final int n, final int n2) {
        return Extra.popup != null && (Extra.sliding != null || in(mouseX(class_310, n), mouseY(class_310, n2), Extra.popX, Extra.popY, Extra.popW, Extra.popH));
    }
    
    private static void popup(final class_310 class_310, final int n, final int n2, final float n3) {
        final long method_4490 = class_310.method_22683().method_4490();
        final boolean leftWas = GLFW.glfwGetMouseButton(method_4490, 0) == 1;
        final boolean rightWas = GLFW.glfwGetMouseButton(method_4490, 1) == 1;
        final boolean b = leftWas && !Extra.leftWas;
        final boolean b2 = rightWas && !Extra.rightWas;
        Extra.leftWas = leftWas;
        Extra.rightWas = rightWas;
        final float mouseX = mouseX(class_310, n);
        final float mouseY = mouseY(class_310, n2);
        if (b2 && (Extra.popup == null || !in(mouseX, mouseY, Extra.popX, Extra.popY, Extra.popW, Extra.popH))) {
            Extra.popup = null;
            for (final Map.Entry entry : Hud.bounds.entrySet()) {
                final float[] array = (float[])entry.getValue();
                if (in(mouseX, mouseY, array[0], array[1], array[2], array[3])) {
                    Extra.popup = (Module)entry.getKey();
                    Extra.popX = mouseX + 8.0f * n3;
                    Extra.popY = mouseY;
                }
            }
        }
        if (b2 && Extra.popup == null && Module.CUSTOM_HAND.enabled && handAt(mouseX, mouseY, n, n2) >= 0) {
            Extra.popup = Module.CUSTOM_HAND;
            Extra.popX = mouseX - 260.0f * n3;
            Extra.popY = mouseY - 320.0f * n3;
        }
        hand(class_310, n, n2, n3, mouseX, mouseY, leftWas, b);
        if (Extra.popup != null) {
            final ArrayList<Setting> list = new ArrayList<Setting>();
            for (final Setting e : Extra.popup.settings) {
                if (!e.hidden) {
                    list.add(e);
                }
            }
            Extra.popW = 240.0f * n3;
            Extra.popH = (74 + list.size() * 40) * n3;
            Extra.popX = Math.max(0.0f, Math.min(Extra.popX, n - Extra.popW));
            Extra.popY = Math.max(0.0f, Math.min(Extra.popY, n2 - Extra.popH));
            Draw.flush(n, n2);
            final float popX = Extra.popX;
            final float popY = Extra.popY;
            Fx.shadow(popX, popY, Extra.popW, Extra.popH, 12.0f * n3, 18.0f * n3, -1879048192);
            Fx.box(popX, popY, Extra.popW, Extra.popH, 12.0f * n3, -233565159);
            Fx.box(popX + 8.0f * n3, popY + 36.0f * n3, Extra.popW - 16.0f * n3, n3, 0.0f, Draw.alpha(Theme.accent(), 0.5f));
            Fx.outline(popX, popY, Extra.popW, Extra.popH, 12.0f * n3, 1.5f * n3, Draw.alpha(Theme.accent(), 0.8f));
            Draw.text(Extra.popup.title, popX + 14.0f * n3, popY + 20.0f * n3, 15.0f * n3, -986891);
            Draw.text("\u00d7", popX + Extra.popW - 22.0f * n3, popY + 20.0f * n3, 18.0f * n3, -6645083);
            if (b && in(mouseX, mouseY, popX + Extra.popW - 32.0f * n3, popY + 6.0f * n3, 28.0f * n3, 28.0f * n3)) {
                Extra.popup = null;
            }
            else {
                final float n4 = popY + 40.0f * n3;
                Draw.text("\u0412\u043a\u043b\u044e\u0447\u0435\u043d\u043e", popX + 14.0f * n3, n4 + 12.0f * n3, 13.0f * n3, -6645083);
                final float n5 = popX + Extra.popW - 52.0f * n3;
                Fx.box(n5, n4 + 3.0f * n3, 38.0f * n3, 18.0f * n3, 9.0f * n3, Extra.popup.enabled ? Theme.accent() : -13619144);
                Fx.circle(n5 + (Extra.popup.enabled ? 29 : 9) * n3, n4 + 12.0f * n3, 7.0f * n3, -1);
                if (b && in(mouseX, mouseY, popX, n4, Extra.popW, 26.0f * n3)) {
                    Extra.popup.enabled = !Extra.popup.enabled;
                    Config.save();
                }
                float n6 = n4 + 30.0f * n3;
                if (!leftWas && Extra.sliding != null) {
                    Extra.sliding = null;
                    Config.save();
                }
                for (Setting sliding : list) {
                    Fx.box(popX + 7.0f * n3, n6 - 2.0f * n3, Extra.popW - 14.0f * n3, 36.0f * n3, 8.0f * n3, 285212671);
                    Draw.text(sliding.name, popX + 14.0f * n3, n6 + 10.0f * n3, 13.0f * n3, -6645083);
                    final boolean b3 = b && in(mouseX, mouseY, popX, n6, Extra.popW, 36.0f * n3);
                    if (sliding.options != null) {
                        final String s = "\u2039 " + sliding.options[(int)sliding.value] + " \u203a";
                        Draw.text(s, popX + Extra.popW - 14.0f * n3 - Draw.width(s, 13.0f * n3), n6 + 10.0f * n3, 13.0f * n3, -986891);
                        if (b3) {
                            sliding.value = (float)(((int)sliding.value + 1) % sliding.options.length);
                            Config.save();
                        }
                    }
                    else if (sliding.color) {
                        Fx.circle(popX + Extra.popW - 22.0f * n3, n6 + 10.0f * n3, 8.0f * n3, sliding.argb());
                        if (b3) {
                            sliding.value = (float)(((int)sliding.value + 1) % (Setting.COLORS.length + 1));
                            Config.save();
                        }
                    }
                    else {
                        final String label = sliding.label();
                        Draw.text(label, popX + Extra.popW - 14.0f * n3 - Draw.width(label, 13.0f * n3), n6 + 10.0f * n3, 13.0f * n3, -986891);
                        final float n7 = popX + 14.0f * n3;
                        final float n8 = Extra.popW - 28.0f * n3;
                        final float n9 = (sliding.value - sliding.min) / (sliding.max - sliding.min);
                        Fx.box(n7, n6 + 24.0f * n3, n8, 4.0f * n3, 2.0f * n3, -13619144);
                        Fx.box(n7, n6 + 24.0f * n3, n8 * n9, 4.0f * n3, 2.0f * n3, Theme.accent());
                        Fx.circle(n7 + n8 * n9, n6 + 26.0f * n3, 6.0f * n3, -1);
                        if (b3 && mouseY > n6 + 16.0f * n3) {
                            Extra.sliding = sliding;
                        }
                        if (Extra.sliding == sliding) {
                            sliding.set(sliding.min + (sliding.max - sliding.min) * Math.max(0.0f, Math.min(1.0f, (mouseX - n7) / n8)));
                        }
                    }
                    n6 += 40.0f * n3;
                }
            }
        }
    }
    
    private static void watchToggles() {
        final Module[] values = Module.values();
        if (Extra.lastEnabled != null) {
            for (int i = 0; i < values.length; ++i) {
                if (values[i].enabled != Extra.lastEnabled[i]) {
                    Extra.lastEnabled[i] = values[i].enabled;
                    Extra.toasts.add(new Toast(values[i].title, values[i].enabled));
                    if (Extra.toasts.size() > 4) {
                        Extra.toasts.remove(0);
                    }
                    if (Module.THEME.get("Sounds") < 1.0f) {
                        Sounds.toggle(values[i].enabled);
                    }
                }
            }
        }
        else {
            Extra.lastEnabled = new boolean[values.length];
            for (int j = 0; j < values.length; ++j) {
                Extra.lastEnabled[j] = values[j].enabled;
            }
        }
    }
    
    private static void toasts(final int n, final int n2, final float n3) {
        if (!Extra.toasts.isEmpty()) {
            final long currentTimeMillis = System.currentTimeMillis();
            Extra.toasts.removeIf(toast2 -> currentTimeMillis - toast2.born > 2000L);
            if (!Extra.toasts.isEmpty()) {
                Draw.flush(n, n2);
                float n4 = n2 - 130.0f * n3;
                for (final Toast toast : Extra.toasts) {
                    final long n5 = currentTimeMillis - toast.born;
                    final float max = Math.max(0.0f, Math.min(1.0f, Math.min(n5 / 180.0f, (2000L - n5) / 300.0f)));
                    final float n6 = Draw.width(toast.text, 14.0f * n3) + 92.0f * n3;
                    final float n7 = n - (n6 + 14.0f * n3) * max;
                    final int n8 = toast.on ? -12723049 : -41613;
                    Fx.shadow(n7, n4, n6, 34.0f * n3, 10.0f * n3, 12.0f * n3, Draw.alpha(-16777216, 0.5f * max));
                    Fx.box(n7, n4, n6, 34.0f * n3, 10.0f * n3, Draw.alpha(-15461351, 0.95f * max));
                    Fx.circle(n7 + 16.0f * n3, n4 + 17.0f * n3, 5.0f * n3, Draw.alpha(n8, max));
                    Draw.text(toast.text, n7 + 30.0f * n3, n4 + 17.0f * n3, 14.0f * n3, Draw.alpha(-986891, max));
                    final String s = toast.on ? "ON" : "OFF";
                    Draw.text(s, n7 + n6 - 12.0f * n3 - Draw.width(s, 13.0f * n3), n4 + 17.0f * n3, 13.0f * n3, Draw.alpha(n8, max));
                    n4 -= 40.0f * n3;
                }
            }
        }
    }
    
    static void clickGui(final class_310 class_310, final int n, final int n2, final float n3, final float n4) {
        watchToggles();
        Fx.box(0.0f, 0.0f, (float)n, (float)n2, 0.0f, 1610612736, Draw.alpha(Theme.accent(), 0.28f));
        ClickGui.render(class_310, n, n2, n3, n4);
        toasts(n, n2, n3);
    }
    
    static {
        toasts = new ArrayList<Toast>();
        effectIcons = new HashMap<String, Integer>();
        EFFECT = Pattern.compile("effect\\.minecraft\\.([a-z_]+)");
    }
    
    private static final class Toast
    {
        final String text;
        final boolean on;
        final long born;
        
        Toast(final String text, final boolean on) {
            this.born = System.currentTimeMillis();
            this.text = text;
            this.on = on;
        }
    }
}
