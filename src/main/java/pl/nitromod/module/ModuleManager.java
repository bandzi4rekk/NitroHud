package pl.nitromod.module;

import net.minecraft.client.gui.DrawContext;
import pl.nitromod.config.ConfigManager;
import pl.nitromod.module.hud.*;
import pl.nitromod.module.world.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        // world / effects
        modules.add(new PerformanceModule());
        modules.add(new SkyModule());
        modules.add(new LightningModule());
        modules.add(new KillEffectModule());
        modules.add(new HitboxModule());
        // HUDs
        modules.add(new FpsHud());
        modules.add(new PingHud());
        modules.add(new KeystrokesHud());
        modules.add(new ReachHud());
        modules.add(new ComboHud());
        modules.add(new CpsHud());
        modules.add(new CoordsHud());
        modules.add(new NametagHud());
        modules.add(new WaypointsHud());
    }

    public List<Module> getModules() { return Collections.unmodifiableList(modules); }

    public List<HudModule> getHuds() {
        List<HudModule> out = new ArrayList<>();
        for (Module m : modules) if (m instanceof HudModule h) out.add(h);
        return out;
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module m : modules) if (type.isInstance(m)) return type.cast(m);
        return null;
    }

    /** Reads saved state without triggering onEnable hooks (the game is not fully started yet). */
    public void loadConfig() {
        for (Module m : modules) {
            ConfigManager.ModuleData d = ConfigManager.data.modules.get(m.getName());
            if (d != null) m.load(d);
        }
    }

    public void startEnabled() {
        for (Module m : modules) if (m.isEnabled()) m.onEnable();
    }

    public void saveConfig() {
        for (Module m : modules) ConfigManager.data.modules.put(m.getName(), m.save());
        ConfigManager.save();
    }

    public void tick() {
        for (Module m : modules) if (m.isEnabled()) m.onTick();
    }

    public void renderHud(DrawContext ctx) {
        for (Module m : modules) if (m instanceof HudModule h && h.isEnabled()) h.render(ctx);
    }
}
