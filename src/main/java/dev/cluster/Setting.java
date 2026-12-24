package dev.cluster;

import java.util.Locale;

public final class Setting
{
    static final int[] COLORS;
    public final String name;
    public final float min;
    public final float max;
    public final float step;
    public final boolean color;
    public float value;
    public String[] options;
    public boolean hidden;
    
    private Setting(final String name, final float value, final float min, final float max, final float step, final boolean color) {
        this.name = name;
        this.value = value;
        this.min = min;
        this.max = max;
        this.step = step;
        this.color = color;
    }
    
    static Setting slider(final String name, final float value, final float min, final float max, final float step) {
        return new Setting(name, value, min, max, step, false);
    }
    
    static Setting colorSetting() {
        return new Setting("Color", 0.0f, 0.0f, (float)Setting.COLORS.length, 1.0f, true);
    }
    
    static Setting modes(final String name, final String... options) {
        final Setting s = new Setting(name, 0.0f, 0.0f, (float)(options.length - 1), 1.0f, false);
        s.options = options;
        return s;
    }
    
    static Setting position(final String name, final float value) {
        final Setting s = new Setting(name, value, 0.0f, 1.0f, 0.001f, false);
        s.hidden = true;
        return s;
    }
    
    void set(final float v) {
        final float snapped = Math.round(v / this.step) * this.step;
        this.value = Math.max(this.min, Math.min(this.max, snapped));
    }
    
    int argb() {
        final int i = (int)this.value;
        return (i == 0) ? Theme.accent() : Setting.COLORS[i - 1];
    }
    
    String label() {
        return (this.step >= 1.0f) ? String.valueOf(Math.round(this.value)) : String.format(Locale.ROOT, "%.2f", this.value);
    }
    
    static {
        COLORS = new int[] { -11688961, -12723049, -41613, -19641, -34087, -1 };
    }
}
