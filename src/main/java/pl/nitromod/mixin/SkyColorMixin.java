package pl.nitromod.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.nitromod.module.world.SkyModule;

@Mixin(ClientWorld.class)
public abstract class SkyColorMixin {
    // CallbackInfoReturnable<Object> + both branches: works whether this version returns an ARGB int or a Vec3d.
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true, require = 0)
    private void nitromod$skyColor(CallbackInfoReturnable<Object> cir) {
        if (!SkyModule.isActive()) return;
        Object v = cir.getReturnValue();
        if (v instanceof Integer i) {
            float b = Math.max((i >> 16) & 255, Math.max((i >> 8) & 255, i & 255)) / 255f;
            float[] c = SkyModule.tint(b);
            cir.setReturnValue(0xFF000000 | ((int) (c[0] * 255) << 16) | ((int) (c[1] * 255) << 8) | (int) (c[2] * 255));
        } else if (v instanceof Vec3d vec) {
            float b = (float) Math.max(vec.x, Math.max(vec.y, vec.z));
            float[] c = SkyModule.tint(b);
            cir.setReturnValue(new Vec3d(c[0], c[1], c[2]));
        }
    }
}
