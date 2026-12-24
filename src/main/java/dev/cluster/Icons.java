package dev.cluster;

import java.util.HashMap;
import com.mojang.blaze3d.textures.GpuTexture;
import org.lwjgl.opengl.GL33C;
import net.minecraft.class_10868;
import net.minecraft.class_742;
import java.nio.ByteBuffer;
import java.io.InputStream;
import java.util.Optional;
import java.io.IOException;
import java.nio.Buffer;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryUtil;
import net.minecraft.class_3298;
import net.minecraft.class_310;
import net.minecraft.class_1309;
import java.util.function.Function;
import net.minecraft.class_7923;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import java.util.Map;

final class Icons
{
    private static final Map<String, Integer> items;
    private static final Map<class_2960, int[]> skins;
    private static long retryAt;
    
    static boolean item(final class_1799 stack, final float x, final float y, final float size) {
        final String name = class_7923.field_41178.method_10221(stack.method_7909()).method_12832();
        final int image = Icons.items.computeIfAbsent(name, Icons::loadItem);
        if (image <= 0) {
            return false;
        }
        final int tint = name.startsWith("leather_") ? -6265536 : -1;
        Draw.image(image, x, y, size, size, x, y, size, size, tint);
        return true;
    }
    
    private static int loadItem(final String name) {
        final String[] array = { "item/" + name, "block/" + name, "block/" + name + "_front", "block/" + name + "_side", "block/" + name + "_top" };
        for (int length = array.length, i = 0; i < length; ++i) {
            final String path = array[i];
            final int image = loadTexture("textures/" + path + ".png");
            if (image > 0) {
                return image;
            }
        }
        return -1;
    }
    
    static boolean mobHead(final class_1309 mob, final float x, final float y, final float size) {
        final String type = class_7923.field_41177.method_10221(mob.method_5864()).method_12832();
        int th = 64;
        int u = 8;
        int v = 8;
        final String s = type;
        String file = null;
        switch (s) {
            case "zombie": {
                file = "zombie/zombie";
                break;
            }
            case "husk": {
                file = "zombie/husk";
                break;
            }
            case "drowned": {
                file = "zombie/drowned";
                break;
            }
            case "skeleton": {
                file = "skeleton/skeleton";
                th = 32;
                break;
            }
            case "stray": {
                file = "skeleton/stray";
                th = 32;
                break;
            }
            case "wither_skeleton": {
                file = "skeleton/wither_skeleton";
                th = 32;
                break;
            }
            case "creeper": {
                file = "creeper/creeper";
                th = 32;
                break;
            }
            case "enderman": {
                file = "enderman/enderman";
                th = 32;
                break;
            }
            case "spider": {
                file = "spider/spider";
                th = 32;
                u = 40;
                v = 12;
                break;
            }
            default: {
                return false;
            }
        }
        final String texture = "textures/entity/" + file + ".png";
        final int image = Icons.items.computeIfAbsent("mob:" + type, key -> loadTexture(texture));
        if (image <= 0) {
            return false;
        }
        final float k = size / 8.0f;
        Draw.image(image, x - u * k, y - v * k, 64.0f * k, th * k, x, y, size, size, -1);
        return true;
    }
    
    static int loadTexture(final String file) {
        final class_2960 id = class_2960.method_60655("minecraft", file);
        final Optional<class_3298> resource = class_310.method_1551().method_1478().method_14486(id);
        if (resource.isEmpty()) {
            return -1;
        }
        try (final InputStream in = resource.get().method_14482()) {
            final byte[] bytes = in.readAllBytes();
            final ByteBuffer buffer = MemoryUtil.memAlloc(bytes.length);
            int n;
            try {
                buffer.put(bytes).flip();
                n = NanoVG.nvgCreateImageMem(Draw.vg, 32, buffer);
            }
            catch (final Throwable throwable) {
                MemoryUtil.memFree((Buffer)buffer);
                throw throwable;
            }
            MemoryUtil.memFree((Buffer)buffer);
            return n;
        }
        catch (final IOException e) {
            return -1;
        }
    }
    
    static boolean head(final class_742 player, final float x, final float y, final float size) {
        final class_2960 path = player.method_52814().comp_1626().comp_3627();
        int[] skin = Icons.skins.get(path);
        if (skin == null) {
            if (System.currentTimeMillis() < Icons.retryAt) {
                return false;
            }
            Icons.retryAt = System.currentTimeMillis() + 1000L;
            skin = copySkin(path);
            if (skin == null) {
                return false;
            }
            Icons.skins.put(path, skin);
        }
        final float k = size / 8.0f;
        Draw.image(skin[0], x - 8.0f * k, y - 8.0f * k, skin[1] * k, skin[2] * k, x, y, size, size, -1);
        Draw.image(skin[0], x - 40.0f * k, y - 8.0f * k, skin[1] * k, skin[2] * k, x, y, size, size, -1);
        return true;
    }
    
    private static int[] copySkin(final class_2960 path) {
        final GpuTexture gpuTexture = class_310.method_1551().method_1531().method_4619(path).method_68004();
        if (!(gpuTexture instanceof class_10868)) {
            return null;
        }
        final class_10868 texture = (class_10868)gpuTexture;
        final int previousTexture = GL33C.glGetInteger(32873);
        final int packBuffer = GL33C.glGetInteger(35053);
        final int rowLength = GL33C.glGetInteger(3330);
        final int skipPixels = GL33C.glGetInteger(3332);
        final int skipRows = GL33C.glGetInteger(3331);
        final int alignment = GL33C.glGetInteger(3333);
        GL33C.glBindBuffer(35051, 0);
        GL33C.glPixelStorei(3330, 0);
        GL33C.glPixelStorei(3332, 0);
        GL33C.glPixelStorei(3331, 0);
        GL33C.glPixelStorei(3333, 1);
        GL33C.glBindTexture(3553, texture.method_68427());
        final int width = GL33C.glGetTexLevelParameteri(3553, 0, 4096);
        final int height = GL33C.glGetTexLevelParameteri(3553, 0, 4097);
        int[] result = null;
        if (width >= 64 && height >= 32) {
            final ByteBuffer pixels = MemoryUtil.memAlloc(width * height * 4);
            try {
                GL33C.glGetTexImage(3553, 0, 6408, 5121, pixels);
                final int image = NanoVG.nvgCreateImageRGBA(Draw.vg, width, height, 32, pixels);
                if (image > 0) {
                    result = new int[] { image, width, height };
                }
            }
            finally {
                MemoryUtil.memFree((Buffer)pixels);
            }
        }
        GL33C.glBindTexture(3553, previousTexture);
        GL33C.glBindBuffer(35051, packBuffer);
        GL33C.glPixelStorei(3330, rowLength);
        GL33C.glPixelStorei(3332, skipPixels);
        GL33C.glPixelStorei(3331, skipRows);
        GL33C.glPixelStorei(3333, alignment);
        return result;
    }
    
    static {
        items = new HashMap<String, Integer>();
        skins = new HashMap<class_2960, int[]>();
    }
}
