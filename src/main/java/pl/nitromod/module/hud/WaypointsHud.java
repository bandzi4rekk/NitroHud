package pl.nitromod.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import pl.nitromod.config.ConfigManager;
import pl.nitromod.config.ConfigManager.Waypoint;
import pl.nitromod.module.HudModule;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WaypointsHud extends HudModule {
    private static final String[] ARROWS = {"\u2191", "\u2197", "\u2192", "\u2198", "\u2193", "\u2199", "\u2190", "\u2196"};

    public WaypointsHud() { super("Waypoints HUD", "Waypoints (/nwp add|del|list|clear)", 140, 60, true); }

    public static String currentDim() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.world == null ? "" : mc.world.getRegistryKey().getValue().toString();
    }

    @Override
    protected List<String> lines() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        List<String> out = new ArrayList<>();
        if (p == null) return List.of("Waypoints: --");
        String dim = currentDim();
        List<Waypoint> list = new ArrayList<>();
        for (Waypoint w : ConfigManager.data.waypoints) if (dim.equals(w.dim)) list.add(w);
        list.sort(Comparator.comparingDouble(w -> dist(p, w)));
        out.add("Waypoints");
        if (list.isEmpty()) out.add("none (/nwp add <name>)");
        for (int i = 0; i < Math.min(6, list.size()); i++) {
            Waypoint w = list.get(i);
            double dx = w.x - p.getX(), dz = w.z - p.getZ();
            float targetYaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float rel = MathHelper.wrapDegrees(targetYaw - p.getYaw());
            int idx = (Math.round(rel / 45f) % 8 + 8) % 8;
            out.add(ARROWS[idx] + " " + w.name + "  " + (int) Math.round(dist(p, w)) + "m");
        }
        return out;
    }

    private static double dist(ClientPlayerEntity p, Waypoint w) {
        return Math.sqrt(Math.pow(w.x - p.getX(), 2) + Math.pow(w.y - p.getY(), 2) + Math.pow(w.z - p.getZ(), 2));
    }
}
