package pl.nitromod.module.world;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.world.Heightmap;
import pl.nitromod.NitroMod;
import pl.nitromod.module.Module;
import pl.nitromod.module.ModuleOption;
import pl.nitromod.util.FakeEntities;

import java.util.Random;

/** Cosmetic (client-side only) lightning strikes around you. */
public class LightningModule extends Module {
    private static final int[] INTERVAL_TICKS = {100, 200, 400, 800};
    private final ModuleOption interval = addOption(new ModuleOption("Interval", new String[]{"5s", "10s", "20s", "40s"}, 1));
    private final Random random = new Random();
    private int counter = 0;

    public LightningModule() {
        super("Lightning", "Random cosmetic lightning", false);
    }

    @Override
    public void onTick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld w = mc.world;
        ClientPlayerEntity p = mc.player;
        if (w == null || p == null) return;
        int target = INTERVAL_TICKS[interval.get()];
        if (++counter < target + random.nextInt(Math.max(1, target / 3))) return;
        counter = 0;
        double ang = random.nextDouble() * Math.PI * 2;
        double dist = 25 + random.nextDouble() * 55;
        double x = p.getX() + Math.cos(ang) * dist;
        double z = p.getZ() + Math.sin(ang) * dist;
        int y = w.getTopY(Heightmap.Type.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
        if (y <= w.getBottomY() + 1) y = (int) p.getY();
        strike(w, x, y, z);
    }

    public static void strike(ClientWorld w, double x, double y, double z) {
        try {
            LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, w);
            bolt.setId(FakeEntities.nextId());
            bolt.setPosition(x, y, z);
            bolt.setCosmetic(true);
            w.addEntity(bolt);
        } catch (Throwable t) {
            NitroMod.LOGGER.error("Lightning failed", t);
        }
    }
}
