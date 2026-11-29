package pl.nitromod.module.hud;

import net.minecraft.client.MinecraftClient;
import pl.nitromod.module.HudModule;

import java.util.List;

public class ComboHud extends HudModule {
    private static int combo = 0;
    private static long lastHit = 0;
    private int lastHurtTime = 0;

    public ComboHud() { super("Combo HUD", "Your current hit combo", 4, 112, true); }

    public static void onHit() {
        combo++;
        lastHit = System.currentTimeMillis();
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        int hurt = mc.player.hurtTime;
        if (hurt > lastHurtTime) combo = 0; // you got hit -> combo broken
        lastHurtTime = hurt;
        if (combo > 0 && System.currentTimeMillis() - lastHit > 4000) combo = 0;
    }

    @Override
    protected List<String> lines() {
        return List.of("Combo: " + combo);
    }
}
