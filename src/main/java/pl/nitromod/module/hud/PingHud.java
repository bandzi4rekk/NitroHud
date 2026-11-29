package pl.nitromod.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import pl.nitromod.module.HudModule;

import java.util.List;

public class PingHud extends HudModule {
    public PingHud() { super("Ping HUD", "Shows your ping", 4, 20, true); }

    @Override
    protected List<String> lines() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayNetworkHandler nh = mc.getNetworkHandler();
        if (nh != null && mc.player != null) {
            PlayerListEntry e = nh.getPlayerListEntry(mc.player.getUuid());
            if (e != null) return List.of("Ping: " + e.getLatency() + " ms");
        }
        return List.of("Ping: --");
    }
}
