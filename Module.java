package dev.hx;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    private final String name;
    private final Category category;
    private final String description;
    private final List<Setting> settings = new ArrayList<>();
    private boolean enabled;

    /** Zgodnosc ze starymi plikami (AutoEat/AutoSprint/AutoTotem/AutoWalk z pierwszej paczki). */
    protected Module(String name) { this(name, Category.RUCH, ""); }

    protected Module(String name, Category category, String description) {
        this.name = name;
        this.category = category;
        this.description = description;
    }

    public final String name() { return name; }
    public final Category category() { return category; }
    public final String description() { return description; }
    public final boolean enabled() { return enabled; }
    public final List<Setting> settings() { return settings; }

    protected final Setting.Bool bool(String settingName, boolean def) {
        Setting.Bool s = new Setting.Bool(settingName, def);
        settings.add(s);
        return s;
    }

    protected final Setting.Num num(String settingName, double def, double min, double max, double step) {
        Setting.Num s = new Setting.Num(settingName, def, min, max, step);
        settings.add(s);
        return s;
    }

    public final void setEnabled(boolean value) {
        if (value == enabled) return;
        enabled = value;
        try {
            if (value) onEnable(Minecraft.getInstance()); else onDisable(Minecraft.getInstance());
        } catch (RuntimeException e) {
            HxClient.LOGGER.error("Modul {}: blad przy {}", name, value ? "wlaczaniu" : "wylaczaniu", e);
        }
    }

    public final void toggle() { setEnabled(!enabled); }

    protected void onEnable(Minecraft mc) { }
    protected void onDisable(Minecraft mc) { }
    public void onTick(Minecraft mc) { }
}
