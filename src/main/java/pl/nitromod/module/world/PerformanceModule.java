package pl.nitromod.module.world;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.SimpleOption;
import pl.nitromod.NitroMod;
import pl.nitromod.module.Module;
import pl.nitromod.module.ModuleOption;

/**
 * FPS boost: lowers the video settings that cost the most FPS and restores them when disabled.
 * Note: a client mod cannot lower real network latency (ping) - it only depends on your connection
 * and the server. "Max FPS" also lowers view/simulation distance, which reduces chunk traffic.
 */
public class PerformanceModule extends Module {
    private final ModuleOption preset = addOption(new ModuleOption("Preset", new String[]{"Balanced", "Max FPS"}, 0));

    private record Snap(CloudRenderMode clouds, Object particles, boolean shadows, int blend, boolean ao,
                        GraphicsMode gfx, boolean vsync, int maxFps, int view, int sim, double entityDist) {}

    private Snap snap;

    public PerformanceModule() {
        super("Performance", "FPS boost (video settings preset)", false);
    }

    @Override public void onEnable() { apply(); }
    @Override public void optionChanged() { if (enabled) apply(); }

    private void apply() {
        try {
            MinecraftClient mc = MinecraftClient.getInstance();
            GameOptions o = mc.options;
            if (o == null) return;
            if (snap == null) {
                snap = new Snap(o.getCloudRenderMode().getValue(), o.getParticles().getValue(),
                        o.getEntityShadows().getValue(), o.getBiomeBlendRadius().getValue(), o.getAo().getValue(),
                        o.getGraphicsMode().getValue(), o.getEnableVsync().getValue(), o.getMaxFps().getValue(),
                        o.getViewDistance().getValue(), o.getSimulationDistance().getValue(),
                        o.getEntityDistanceScaling().getValue());
            }
            o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            setEnumByName(o.getParticles(), "DECREASED");
            o.getEntityShadows().setValue(false);
            o.getBiomeBlendRadius().setValue(1);
            o.getAo().setValue(false);
            o.getGraphicsMode().setValue(GraphicsMode.FAST);
            o.getEnableVsync().setValue(false);
            o.getMaxFps().setValue(260);
            if (preset.get() == 1) {
                o.getViewDistance().setValue(Math.min(snap.view(), 8));
                o.getSimulationDistance().setValue(Math.min(snap.sim(), 6));
                o.getEntityDistanceScaling().setValue(Math.min(snap.entityDist(), 0.75));
            } else {
                o.getViewDistance().setValue(snap.view());
                o.getSimulationDistance().setValue(snap.sim());
                o.getEntityDistanceScaling().setValue(snap.entityDist());
            }
        } catch (Throwable t) {
            NitroMod.LOGGER.error("Performance preset failed", t);
        }
    }

    @Override
    public void onDisable() {
        if (snap == null) return;
        try {
            GameOptions o = MinecraftClient.getInstance().options;
            o.getCloudRenderMode().setValue(snap.clouds());
            setRaw(o.getParticles(), snap.particles());
            o.getEntityShadows().setValue(snap.shadows());
            o.getBiomeBlendRadius().setValue(snap.blend());
            o.getAo().setValue(snap.ao());
            o.getGraphicsMode().setValue(snap.gfx());
            o.getEnableVsync().setValue(snap.vsync());
            o.getMaxFps().setValue(snap.maxFps());
            o.getViewDistance().setValue(snap.view());
            o.getSimulationDistance().setValue(snap.sim());
            o.getEntityDistanceScaling().setValue(snap.entityDist());
        } catch (Throwable t) {
            NitroMod.LOGGER.error("Restoring settings failed", t);
        }
        snap = null;
    }

    // Particles enum class has a different name/package between versions, so it is handled by reflection-free generics.
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setEnumByName(SimpleOption opt, String name) {
        Object cur = opt.getValue();
        if (!(cur instanceof Enum e)) return;
        for (Object c : e.getDeclaringClass().getEnumConstants()) {
            if (((Enum) c).name().equals(name)) { opt.setValue(c); return; }
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setRaw(SimpleOption opt, Object value) {
        opt.setValue(value);
    }
}
