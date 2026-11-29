package pl.nitromod.module.world;

import net.minecraft.client.MinecraftClient;
import pl.nitromod.module.Module;

/** Uses the vanilla hitbox renderer (same as F3+B). */
public class HitboxModule extends Module {
    public HitboxModule() {
        super("Hitboxes", "Show entity hitboxes", false);
    }

    @Override public void onEnable() { set(true); }
    @Override public void onDisable() { set(false); }
    @Override public void onTick() { set(true); }

    private void set(boolean v) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getEntityRenderDispatcher() != null) mc.getEntityRenderDispatcher().setRenderHitboxes(v);
    }
}
