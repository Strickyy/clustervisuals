package dev.cluster;

import java.util.Arrays;

public enum Module
{
    TARGET_ESP("Target ESP", "\u042d\u0444\u0444\u0435\u043a\u0442 \u043d\u0430 \u0446\u0435\u043b\u0438 \u043f\u043e\u0441\u043b\u0435 \u0443\u0434\u0430\u0440\u0430", Tab.VISUALS, new Setting[] { Setting.modes("Mode", "\u041f\u0440\u0438\u0437\u0440\u0430\u043a\u0438", "Lightning", "Scan", "\u041a\u0432\u0430\u0434\u0440\u0430\u0442"), Setting.colorSetting(), Setting.slider("Size", 1.0f, 0.5f, 2.0f, 0.05f), Setting.slider("Speed", 1.0f, 0.3f, 3.0f, 0.1f) }), 
    JUMP_CIRCLES("Jump Circles", "\u041a\u0440\u0443\u0433\u0438 \u043f\u0440\u0438 \u043f\u0440\u044b\u0436\u043a\u0435", Tab.VISUALS, new Setting[] { Setting.modes("Mode", "Ring", "Double", "Disc"), Setting.colorSetting(), Setting.slider("Radius", 1.5f, 0.6f, 3.0f, 0.1f), Setting.slider("Duration", 0.9f, 0.4f, 2.0f, 0.1f), Setting.slider("Width", 3.0f, 1.0f, 8.0f, 1.0f) }), 
    LANDING("Landing Point", "Точка приземления", Tab.VISUALS, new Setting[] { Setting.colorSetting(), Setting.slider("Radius", 0.7f, 0.3f, 1.5f, 0.05f), Setting.slider("Fill", 0.22f, 0.05f, 0.6f, 0.01f), Setting.slider("Min Height", 1.5f, 0.5f, 8.0f, 0.5f) }), 
    HIT_PARTICLES("Hit Particles", "\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435", Tab.VISUALS, new Setting[] { Setting.modes("Mode", "Orbs", "Stars", "Hearts", "Sparks"), Setting.colorSetting(), Setting.slider("Count", 24.0f, 6.0f, 60.0f, 2.0f), Setting.slider("Size", 1.0f, 0.5f, 2.5f, 0.1f), Setting.slider("Speed", 1.2f, 0.4f, 3.0f, 0.1f) }), 
    CUSTOM_PARTICLES("Custom Particles", "\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u0432\u043e\u043a\u0440\u0443\u0433 \u0442\u0435\u0431\u044f", Tab.VISUALS, new Setting[] { Setting.modes("Mode", "Snow", "Fireflies", "Stars"), Setting.colorSetting(), Setting.slider("Count", 80.0f, 20.0f, 250.0f, 10.0f), Setting.slider("Size", 1.0f, 0.5f, 2.5f, 0.1f), Setting.slider("Radius", 10.0f, 4.0f, 24.0f, 1.0f) }), 
    CUSTOM_WORLD("Custom World", "\u0412\u0440\u0435\u043c\u044f \u0441\u0443\u0442\u043e\u043a \u0438 \u043d\u0430\u0441\u044b\u0449\u0435\u043d\u043d\u043e\u0441\u0442\u044c", Tab.VISUALS, new Setting[] { Setting.modes("Change Time", "Off", "On"), Setting.slider("Time", 18000.0f, 0.0f, 24000.0f, 250.0f), Setting.slider("Saturation", 1.25f, 0.0f, 2.5f, 0.05f) }), 
    CHINA_HAT("China Hat", "\u0428\u043b\u044f\u043f\u0430 (\u0432\u0438\u0434 \u043e\u0442 3-\u0433\u043e \u043b\u0438\u0446\u0430)", Tab.VISUALS, new Setting[] { Setting.modes("Mode", "Cone", "Halo"), Setting.colorSetting(), Setting.slider("Radius", 0.55f, 0.3f, 1.0f, 0.05f), Setting.slider("Height", 0.28f, 0.1f, 0.7f, 0.02f) }), 
    CROSSHAIR("Crosshair", "\u0421\u0432\u043e\u0439 \u043f\u0440\u0438\u0446\u0435\u043b", Tab.VISUALS, new Setting[] { Setting.modes("Mode", "Cross", "Dot", "Circle", "\u0421\u0432\u043e\u0439"), Setting.colorSetting(), Setting.slider("Gap", 4.0f, 0.0f, 12.0f, 1.0f), Setting.slider("Length", 7.0f, 2.0f, 18.0f, 1.0f), Setting.slider("Thickness", 2.0f, 1.0f, 6.0f, 1.0f) }), 
    WATERMARK("Watermark", "\u041d\u0430\u0437\u0432\u0430\u043d\u0438\u0435 \u0438 FPS", Tab.HUD, hud(0.5f, 0.04f)), 
    TARGET_HUD("Target HUD", "\u0413\u043e\u043b\u043e\u0432\u0430 \u0438 \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435 \u0446\u0435\u043b\u0438", Tab.HUD, hud(0.5f, 0.62f, Setting.modes("Icon", "Left", "Right"))), 
    ARMOR_HUD("Armor HUD", "\u0411\u0440\u043e\u043d\u044f \u0438 \u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c", Tab.HUD, hud(0.5f, 0.83f)), 
    POTIONS("Potion Effects", "\u0410\u043a\u0442\u0438\u0432\u043d\u044b\u0435 \u044d\u0444\u0444\u0435\u043a\u0442\u044b", Tab.HUD, hud(0.5f, 0.1f)), 
    TOGGLE_SPRINT("Toggle Sprint", "\u041f\u043e\u0441\u0442\u043e\u044f\u043d\u043d\u044b\u0439 \u0431\u0435\u0433", Tab.UTILITIES, new Setting[0]), 
    ZOOM("Zoom", "\u041f\u0440\u0438\u0431\u043b\u0438\u0436\u0435\u043d\u0438\u0435 \u043d\u0430 \u043a\u043b\u0430\u0432\u0438\u0448\u0435 C", Tab.UTILITIES, new Setting[] { Setting.slider("Power", 3.0f, 2.0f, 8.0f, 0.5f) }), 
    THEME("Theme", "\u0426\u0432\u0435\u0442 \u0432\u0441\u0435\u0433\u043e \u043a\u043b\u0438\u0435\u043d\u0442\u0430", Tab.THEME, new Setting[] { Setting.slider("Hue", 252.0f, 0.0f, 360.0f, 1.0f), Setting.slider("Saturation", 0.65f, 0.0f, 1.0f, 0.01f), Setting.slider("Brightness", 1.0f, 0.4f, 1.0f, 0.01f), Setting.modes("Glow", "On", "Off") }), 
    TRAILS("Trails", "\u041b\u0435\u043d\u0442\u044b \u0437\u0430 \u0438\u0433\u0440\u043e\u043a\u043e\u043c", Tab.VISUALS, new Setting[] { Setting.modes("Mode", "Ribbon", "Line"), Setting.colorSetting(), Setting.slider("Length", 0.8f, 0.3f, 2.5f, 0.1f), Setting.slider("Width", 1.0f, 0.3f, 3.0f, 0.1f) }), 
    INVENTORY_HUD("Inventory HUD", "\u0418\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435", Tab.HUD, hud(0.85f, 0.85f)), 
    HIT_COLOR("Hit Color", "\u0426\u0432\u0435\u0442 \u043c\u043e\u0431\u0430 \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435", Tab.UTILITIES, new Setting[] { red(), Setting.slider("Strength", 0.3f, 0.1f, 0.9f, 0.05f) }), 
    CUSTOM_HAND("Custom Hand", "\u0420\u0430\u0437\u043c\u0435\u0440 \u0438 \u043f\u043e\u043b\u043e\u0436\u0435\u043d\u0438\u0435 \u0440\u0443\u043a\u0438", Tab.VISUALS, new Setting[] { Setting.slider("Size", 1.0f, 0.3f, 2.0f, 0.05f), Setting.slider("X", 0.0f, -1.5f, 1.5f, 0.01f), Setting.slider("Y", 0.0f, -1.5f, 1.5f, 0.01f) }), 
    ASPECT("Aspect Ratio", "\u0420\u0430\u0441\u0442\u044f\u0433 \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438", Tab.UTILITIES, new Setting[] { Setting.slider("Stretch", 1.33f, 0.6f, 1.8f, 0.01f) }), 
    FREE_LOOK("Free Look", "\u041e\u0441\u043c\u043e\u0442\u0440: \u0434\u0435\u0440\u0436\u0438 \u043b\u0435\u0432\u044b\u0439 Alt", Tab.UTILITIES, new Setting[0]), 
    MOTION_BLUR("Motion Blur", "\u041c\u044f\u0433\u043a\u043e\u0435 \u0440\u0430\u0437\u043c\u044b\u0442\u0438\u0435 \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u044f", Tab.UTILITIES, new Setting[] { Setting.slider("Strength", 0.35f, 0.1f, 1.0f, 0.05f) });
    
    public final String title;
    public final String description;
    public final Tab tab;
    public Setting[] settings;
    public boolean enabled;
    public float anim;
    public float hover;
    
    private Module(final String title, final String description, final Tab tab, final Setting[] settings) {
        this.title = title;
        this.description = description;
        this.tab = tab;
        this.settings = settings;
    }
    
    private static Setting red() {
        final Setting colorSetting = Setting.colorSetting();
        colorSetting.value = 3.0f;
        return colorSetting;
    }
    
    private static Setting[] hud(final float n, final float n2, final Setting setting) {
        final Setting[] hud = hud(n, n2);
        final Setting[] array = Arrays.copyOf(hud, hud.length + 1);
        array[hud.length] = setting;
        return array;
    }
    
    private static Setting[] hud(final float value, final float value2) {
        return new Setting[] { Setting.modes("Style", "Glass", "Black"), Setting.colorSetting(), Setting.slider("Scale", 1.0f, 0.6f, 1.8f, 0.05f), Setting.slider("Opacity", 1.0f, 0.2f, 1.0f, 0.05f), Setting.position("PosX", value), Setting.position("PosY", value2) };
    }
    
    public float get(final String s) {
        return this.setting(s).value;
    }
    
    public int color() {
        return this.setting("Color").argb();
    }
    
    public int mode() {
        return (int)this.get("Mode");
    }
    
    Setting setting(final String s) {
        for (final Setting setting : this.settings) {
            if (setting.name.equals(s)) {
                return setting;
            }
        }
        throw new IllegalArgumentException(s);
    }
    
    public enum Tab
    {
        VISUALS("Visuals"), 
        HUD("HUD"), 
        UTILITIES("Utilities"), 
        THEME("Theme");
        
        public final String title;
        
        private Tab(final String title) {
            this.title = title;
        }
    }
}
