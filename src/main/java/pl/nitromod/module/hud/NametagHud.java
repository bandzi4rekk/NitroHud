package pl.nitromod.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import pl.nitromod.module.HudModule;
import pl.nitromod.module.world.CorpseEntity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Panel with nearby players: name, health and distance. */
public class NametagHud extends HudModule {
    public NametagHud() { super("Nametag HUD", "Nearby players: name, HP, distance", 140, 4, false); }

    @Override
    protected List<String> lines() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return List.of("Nearby: --");
        List<AbstractClientPlayerEntity> ps = new ArrayList<>(mc.world.getPlayers());
        ps.removeIf(p -> p == mc.player || p instanceof CorpseEntity || mc.player.squaredDistanceTo(p) > 64 * 64);
        ps.sort(Comparator.comparingDouble(p -> mc.player.squaredDistanceTo(p)));
        List<String> out = new ArrayList<>();
        out.add("Nearby players");
        if (ps.isEmpty()) out.add("none");
        for (int i = 0; i < Math.min(6, ps.size()); i++) {
            AbstractClientPlayerEntity p = ps.get(i);
            int hp = (int) Math.ceil(p.getHealth() + p.getAbsorptionAmount());
            int dist = (int) Math.round(mc.player.distanceTo(p));
            out.add(p.getName().getString() + "  " + hp + " HP  " + dist + "m");
        }
        return out;
    }
}
