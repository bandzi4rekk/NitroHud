package pl.nitromod.module;

import pl.nitromod.config.ConfigManager.ModuleData;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    private final String name;
    private final String description;
    protected boolean enabled;
    protected final List<ModuleOption> options = new ArrayList<>();

    protected Module(String name, String description, boolean enabledByDefault) {
        this.name = name;
        this.description = description;
        this.enabled = enabledByDefault;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }
    public List<ModuleOption> getOptions() { return options; }

    protected <T extends ModuleOption> T addOption(T option) {
        options.add(option);
        return option;
    }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
    }

    public void toggle() { setEnabled(!enabled); }

    /** Called when the person changes an option in the settings screen. */
    public void optionChanged() {}
    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}

    public void load(ModuleData d) {
        enabled = d.enabled;
        for (ModuleOption o : options) {
            Integer v = d.options == null ? null : d.options.get(o.name);
            if (v != null) o.set(v);
        }
    }

    public ModuleData save() {
        ModuleData d = new ModuleData();
        d.enabled = enabled;
        for (ModuleOption o : options) d.options.put(o.name, o.get());
        return d;
    }
}
