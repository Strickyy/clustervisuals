package dev.cluster;

final class Theme
{
    static int accent() {
        final Module m = Module.THEME;
        return hsv(m.get("Hue") / 360.0f, m.get("Saturation"), m.get("Brightness"));
    }
    
    static int hsv(final float h, final float s, final float v) {
        final float r = channel(h + 1.0f, s, v);
        final float g = channel(h + 0.6666667f, s, v);
        final float b = channel(h + 0.33333334f, s, v);
        return 0xFF000000 | (int)(r * 255.0f) << 16 | (int)(g * 255.0f) << 8 | (int)(b * 255.0f);
    }
    
    private static float channel(final float t, final float s, final float v) {
        final float k = Math.abs(t % 1.0f * 6.0f - 3.0f) - 1.0f;
        return v * (1.0f - s + s * Math.max(0.0f, Math.min(1.0f, k)));
    }
    
    static int shade(final int argb, final float amount) {
        final int target = (amount > 0.0f) ? 255 : 0;
        final float a = Math.abs(amount);
        int out = argb & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            final int c = argb >> shift & 0xFF;
            out |= (int)(c + (target - c) * a) << shift;
        }
        return out;
    }
}
