package dev.cluster;

import java.util.EnumMap;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_742;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import java.util.ArrayList;
import java.util.Iterator;
import org.lwjgl.glfw.GLFW;
import net.minecraft.class_408;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import java.util.Map;

final class Hud
{
    private static final int WHITE = -986891;
    private static final int GRAY = -6645083;
    private static final int DARK = -14277073;
    static final Map<Module, float[]> bounds;
    private static Module dragging;
    private static float grabX;
    private static float grabY;
    private static float shownHealth;
    private static boolean wasDown;
    
    static void render(final class_310 class_310, final int n, final int n2, final float n3, final class_1309 class_311) {
        final boolean b = class_310.field_1755 instanceof class_408;
        Hud.bounds.clear();
        watermark(class_310, n, n2, n3);
        Extra.potions(class_310, n, n2, n3, b);
        targetHud(class_310, n, n2, n3, (class_1309)((b && class_311 == null) ? class_310.field_1724 : class_311));
        Extra.armor(class_310, n, n2, n3);
        Extra.inventory(class_310, n, n2, n3);
        Extra.drag(class_310, n, n2, b);
    }
    
    static float[] place(final Module module, final float n, final float n2, final int n3, final int n4) {
        final float[] array = { Math.max(0.0f, Math.min(n3 - n, module.get("PosX") * n3 - n / 2.0f)), Math.max(0.0f, Math.min(n4 - n2, module.get("PosY") * n4 - n2 / 2.0f)), n, n2 };
        Hud.bounds.put(module, array);
        return array;
    }
    
    static void drag(final class_310 class_310, final int n, final int n2, final boolean b) {
        final boolean wasDown = GLFW.glfwGetMouseButton(class_310.method_22683().method_4490(), 0) == 1;
        final boolean b2 = wasDown && !Hud.wasDown;
        Hud.wasDown = wasDown;
        if (!b || !wasDown) {
            if (Hud.dragging != null) {
                Config.save();
            }
            Hud.dragging = null;
        }
        if (b) {
            final float n3 = (float)(class_310.field_1729.method_1603() * n / class_310.method_22683().method_4480());
            final float n4 = (float)(class_310.field_1729.method_1604() * n2 / class_310.method_22683().method_4507());
            for (final Map.Entry entry : Hud.bounds.entrySet()) {
                final float[] array = (float[])entry.getValue();
                final boolean b3 = n3 >= array[0] && n3 <= array[0] + array[2] && n4 >= array[1] && n4 <= array[1] + array[3];
                Fx.outline(array[0] - 4.0f, array[1] - 4.0f, array[2] + 8.0f, array[3] + 8.0f, 12.0f, 1.5f, b3 ? -855638017 : 1442840575);
                if (b3 && b2 && Hud.dragging == null) {
                    Hud.dragging = (Module)entry.getKey();
                    Hud.grabX = array[0] + array[2] / 2.0f - n3;
                    Hud.grabY = array[1] + array[3] / 2.0f - n4;
                }
            }
            if (Hud.dragging != null) {
                float n5 = n3 + Hud.grabX;
                if (Math.abs(n5 - n / 2.0f) < 12.0f) {
                    n5 = n / 2.0f;
                    Fx.box(n5 - 0.5f, 0.0f, 1.0f, (float)n2, 0.0f, 1728053247);
                }
                if (Hud.dragging == Module.ARMOR_HUD) {
                    final float[] array2 = Hud.bounds.get(Hud.dragging);
                    if (array2 != null && Math.abs(n5 - array2[0] - array2[2] / 2.0f) + Math.abs(n4 + Hud.grabY - array2[1] - array2[3] / 2.0f) > 6.0f) {
                        Hud.dragging.setting("Snap").value = 1.0f;
                    }
                    else if (Hud.dragging.get("Snap") == 0.0f) {
                        return;
                    }
                }
                float n6 = n4 + Hud.grabY;
                final float[] array3 = Hud.bounds.get(Hud.dragging);
                if (array3 != null) {
                    float n7 = Math.round((n5 - array3[2] / 2.0f) / 8.0f) * 8.0f;
                    float n8 = Math.round((n6 - array3[3] / 2.0f) / 8.0f) * 8.0f;
                    if (n7 < 16.0f) {
                        n7 = 8.0f;
                    }
                    if (n8 < 16.0f) {
                        n8 = 8.0f;
                    }
                    if (n7 + array3[2] > n - 16.0f) {
                        n7 = n - 8.0f - array3[2];
                    }
                    if (n5 != n / 2.0f) {
                        n5 = n7 + array3[2] / 2.0f;
                    }
                    if (n8 + array3[3] > n2 - 16.0f) {
                        n8 = n2 - 8.0f - array3[3];
                    }
                    n6 = n8 + array3[3] / 2.0f;
                }
                Hud.dragging.setting("PosX").set(n5 / n);
                Hud.dragging.setting("PosY").set(n6 / n2);
            }
        }
    }
    
    private static void watermark(final class_310 class_310, final int n, final int n2, final float n3) {
        final Module watermark = Module.WATERMARK;
        if (watermark.enabled) {
            final float n4 = n3 * watermark.get("Scale");
            final String s = "Cluster Visuals";
            final String s2 = class_310.method_47599() + " fps";
            final float width = Draw.width(s, 16.0f * n4);
            final float[] place = place(watermark, width + Draw.width(s2, 14.0f * n4) + 78.0f * n4, 36.0f * n4, n, n2);
            Draw.panel(place[0], place[1], place[2], place[3], 11.0f * n4, watermark);
            Draw.logo(place[0] + 7.0f * n4, place[1] + 7.0f * n4, 22.0f * n4);
            Draw.text(s, place[0] + 38.0f * n4, place[1] + 18.0f * n4, 16.0f * n4, -986891);
            Fx.box(place[0] + 48.0f * n4 + width, place[1] + 10.0f * n4, 2.0f * n4, 16.0f * n4, n4, watermark.color());
            Draw.text(s2, place[0] + 60.0f * n4 + width, place[1] + 18.0f * n4, 14.0f * n4, watermark.color());
        }
    }
    
    private static void potions(final class_310 class_310, final int n, final int n2, final float n3, final boolean b) {
        final Module potions = Module.POTIONS;
        if (potions.enabled) {
            final float n4 = n3 * potions.get("Scale");
            final ArrayList<String> list = new ArrayList<String>();
            for (final Object effect : class_310.field_1724.method_6026()) {
                final class_1293 class_311 = (class_1293)effect;
                final int n5 = class_311.method_5584() / 20;
                list.add(((class_1291)class_311.method_5579().comp_349()).method_5560().getString() + ((class_311.method_5578() > 0) ? (" " + (class_311.method_5578() + 1)) : "") + "  " + (class_311.method_48559() ? "\u221e" : n5 / 60 + ":" + String.format("%02d", n5 % 60)));
            }
            if (list.isEmpty() && b) {
                list.add("Potion Effects");
            }
            if (!list.isEmpty()) {
                float n6 = -6.0f * n4;
                final Iterator iterator2 = list.iterator();
                while (iterator2.hasNext()) {
                    n6 += Draw.width((String)iterator2.next(), 14.0f * n4) + 30.0f * n4;
                }
                final float[] place = place(potions, n6, 28.0f * n4, n, n2);
                float n7 = place[0];
                for (final String s : list) {
                    final float n8 = Draw.width(s, 14.0f * n4) + 24.0f * n4;
                    Draw.panel(n7, place[1], n8, place[3], 14.0f * n4, potions);
                    Draw.text(s, n7 + 12.0f * n4, place[1] + 14.0f * n4, 14.0f * n4, -986891);
                    n7 += n8 + 6.0f * n4;
                }
            }
        }
    }
    
    private static void targetHud(final class_310 class_310, final int n, final int n2, final float n3, final class_1309 mob) {
        final Module target_HUD = Module.TARGET_HUD;
        if (target_HUD.enabled && mob != null) {
            final float n4 = n3 * target_HUD.get("Scale");
            final float max = Math.max(0.0f, Math.min(1.0f, mob.method_6032() / mob.method_6063()));
            Hud.shownHealth += (max - Hud.shownHealth) * 0.08f;
            final String string = mob.method_5477().getString();
            final String s = (int)Math.ceil(mob.method_6032()) + " / " + (int)Math.ceil(mob.method_6063()) + " HP";
            final float[] place = place(target_HUD, Math.max(210.0f * n4, Draw.width(string, 16.0f * n4) + 90.0f * n4), 64.0f * n4, n, n2);
            final float n5 = place[0];
            final float n6 = place[1];
            Draw.panel(n5, n6, place[2], place[3], 12.0f * n4, target_HUD);
            final boolean b = target_HUD.get("Icon") == 1.0f;
            final float n7 = 48.0f * n4;
            final float n8 = b ? (n5 + place[2] - n7 - 8.0f * n4) : (n5 + 8.0f * n4);
            final float n9 = n6 + 8.0f * n4;
            if (!((mob instanceof class_742) ? Icons.head((class_742)mob, n8, n9, n7) : Icons.mobHead(mob, n8, n9, n7))) {
                Fx.box(n8, n9, n7, n7, 8.0f * n4, -14277073);
                final String s2 = string.isEmpty() ? "?" : string.substring(0, 1);
                Draw.text(s2, n8 + (n7 - Draw.width(s2, 24.0f * n4)) / 2.0f, n9 + n7 / 2.0f, 24.0f * n4, target_HUD.color());
            }
            final float n10 = b ? (n5 + 10.0f * n4) : (n5 + 66.0f * n4);
            final float n11 = place[2] - 76.0f * n4;
            Draw.text(string, n10, n6 + 17.0f * n4, 16.0f * n4, -986891);
            Draw.text(s, n10, n6 + 34.0f * n4, 12.0f * n4, -6645083);
            Fx.box(n10, n6 + 46.0f * n4, n11, 8.0f * n4, 4.0f * n4, -14277073);
            Fx.box(n10, n6 + 46.0f * n4, n11 * Math.max(Hud.shownHealth, max), 8.0f * n4, 4.0f * n4, Draw.alpha(-1, 0.55f));
            Fx.box(n10, n6 + 46.0f * n4, n11 * Math.min(Hud.shownHealth, max), 8.0f * n4, 4.0f * n4, target_HUD.color());
        }
    }
    
    static void inventory(final class_310 class_310, final int n, final int n2, final float n3) {
        final Module inventory_HUD = Module.INVENTORY_HUD;
        if (inventory_HUD.enabled) {
            final float n4 = n3 * inventory_HUD.get("Scale");
            final float n5 = 34.0f * n4;
            final float[] place = place(inventory_HUD, n5 * 9.0f + 12.0f * n4, n5 * 3.0f + 32.0f * n4, n, n2);
            Draw.panel(place[0], place[1], place[2], place[3], 12.0f * n4, inventory_HUD);
            Draw.text("\u0418\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c", place[0] + 10.0f * n4, place[1] + 13.0f * n4, 13.0f * n4, -986891);
            for (int i = 0; i < 27; ++i) {
                final class_1799 method_5438 = class_310.field_1724.method_31548().method_5438(i + 9);
                final float n6 = place[0] + 6.0f * n4 + i % 9 * n5;
                final float n7 = place[1] + 26.0f * n4 + i / 9 * n5;
                Fx.box(n6 + n4, n7 + n4, n5 - 2.0f * n4, n5 - 2.0f * n4, 6.0f * n4, 419430399);
                if (!method_5438.method_7960()) {
                    if (!Icons.item(method_5438, n6 + 4.0f * n4, n7 + 4.0f * n4, 26.0f * n4)) {
                        Draw.text("?", n6 + 12.0f * n4, n7 + 17.0f * n4, 16.0f * n4, -986891);
                    }
                    if (method_5438.method_7947() > 1) {
                        final String value = String.valueOf(method_5438.method_7947());
                        Draw.text(value, n6 + n5 - 2.0f * n4 - Draw.width(value, 12.0f * n4), n7 + 26.0f * n4, 12.0f * n4, -1);
                    }
                }
            }
        }
    }
    
    static void armor(final class_310 class_310, final int n, final int n2, final float n3) {
        final Module armor_HUD = Module.ARMOR_HUD;
        if (armor_HUD.enabled) {
            final float n4 = n3 * armor_HUD.get("Scale");
            final class_1304[] array = { class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166 };
            final float[] armorRect = Extra.armorRect(class_310, n, n2);
            Hud.bounds.put(armor_HUD, armorRect);
            final float n5 = armorRect[3] / 56.0f;
            final float n6 = (armorRect[2] - 12.0f * n5) / 4.0f;
            Draw.panel(armorRect[0], armorRect[1], armorRect[2], armorRect[3], 16.0f * n5, armor_HUD);
            for (int i = 0; i < 4; ++i) {
                final class_1799 method_6118 = class_310.field_1724.method_6118(array[i]);
                final float x = armorRect[0] + 6.0f * n5 + i * n6 + 7.0f * n5;
                final float y = armorRect[1] + 8.0f * n5;
                final float size = 32.0f * n5;
                if (method_6118.method_7960()) {
                    Fx.box(x + 4.0f * n5, y + 4.0f * n5, size - 8.0f * n5, size - 8.0f * n5, 6.0f * n5, 822083583);
                }
                else {
                    if (!Icons.item(method_6118, x, y, size)) {
                        Draw.text("?", x + 12.0f * n5, y + 16.0f * n5, 18.0f * n5, -986891);
                    }
                    float n7 = 1.0f;
                    if (method_6118.method_7963()) {
                        n7 = 1.0f - method_6118.method_7919() / (float)method_6118.method_7936();
                    }
                    final int n8 = (n7 > 0.5f) ? -12723049 : ((n7 > 0.2f) ? -19641 : -41613);
                    Fx.box(x, y + 37.0f * n5, size, 4.0f * n5, 2.0f * n5, -14277073);
                    Fx.box(x, y + 37.0f * n5, size * n7, 4.0f * n5, 2.0f * n5, n8);
                }
            }
        }
    }
    
    static {
        bounds = new EnumMap<Module, float[]>(Module.class);
        Hud.shownHealth = 1.0f;
    }
}
