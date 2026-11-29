package pl.nitromod.module.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import pl.nitromod.module.HudModule;

import java.util.List;
import java.util.Locale;

public class CoordsHud extends HudModule {
    public CoordsHud() { super("Coordinates HUD", "XYZ and facing direction", 4, 52, true); }

    @Override
    protected List<String> lines() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return List.of("XYZ: --");
        String dir = p.getHorizontalFacing().asString();
        dir = Character.toUpperCase(dir.charAt(0)) + dir.substring(1);
        return List.of(
                String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", p.getX(), p.getY(), p.getZ()),
                "Facing: " + dir
        );
    }
}
