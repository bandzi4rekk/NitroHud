package pl.nitromod.module.hud;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import pl.nitromod.module.HudModule;

import java.util.List;
import java.util.Locale;

public class ReachHud extends HudModule {
    private static double lastReach = -1;

    public ReachHud() { super("Reach HUD", "Distance of your last hit", 4, 96, true); }

    /** Distance from your eyes to the closest point of the target's hitbox. */
    public static void record(PlayerEntity player, Entity target) {
        Vec3d eye = player.getEyePos();
        Box b = target.getBoundingBox();
        double cx = MathHelper.clamp(eye.x, b.minX, b.maxX);
        double cy = MathHelper.clamp(eye.y, b.minY, b.maxY);
        double cz = MathHelper.clamp(eye.z, b.minZ, b.maxZ);
        lastReach = eye.distanceTo(new Vec3d(cx, cy, cz));
    }

    @Override
    protected List<String> lines() {
        return List.of(lastReach < 0 ? "Reach: --" : String.format(Locale.ROOT, "Reach: %.2f", lastReach));
    }
}
