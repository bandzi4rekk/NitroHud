package pl.nitromod.module.world;

import net.minecraft.client.MinecraftClient;
import net.minecraft.world.World;
import pl.nitromod.module.Module;
import pl.nitromod.module.ModuleOption;

import java.awt.Color;

/** Overrides the overworld sky/fog colour. The actual hooks live in the two mixins. */
public class SkyModule extends Module {
    private static final String[] NAMES = {"Blue", "Cyan", "Purple", "Pink", "Red", "Green", "Orange", "Rainbow"};
    private static final int[] COLORS = {0x3A7BFF, 0x2EE6FF, 0x9B3BFF, 0xFF5FB8, 0xFF3B3B, 0x3BFF7A, 0xFF9A3B, 0};

    private static SkyModule instance;
    private final ModuleOption color = addOption(new ModuleOption("Color", NAMES, 0));

    public SkyModule() {
        super("Sky", "Custom sky colour", false);
        instance = this;
    }

    public static boolean isActive() {
        if (instance == null || !instance.isEnabled()) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.world != null && mc.world.getRegistryKey() == World.OVERWORLD;
    }

    private static int rgb() {
        int i = instance.color.get();
        if (i == NAMES.length - 1) {
            return Color.HSBtoRGB(((System.currentTimeMillis() / 30) % 360) / 360f, 0.55f, 1f) & 0xFFFFFF;
        }
        return COLORS[i];
    }

    /** Selected colour scaled by the original brightness, so nights stay dark. Returns {r,g,b} in 0..1. */
    public static float[] tint(float brightness) {
        int c = rgb();
        float b = Math.max(0f, Math.min(1f, brightness));
        return new float[]{((c >> 16) & 255) / 255f * b, ((c >> 8) & 255) / 255f * b, (c & 255) / 255f * b};
    }
}
