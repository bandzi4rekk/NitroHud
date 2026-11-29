package pl.nitromod.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.nitromod.module.world.SkyModule;

@Mixin(BackgroundRenderer.class)
public abstract class FogColorMixin {
    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 0)
    private static void nitromod$fogColor(CallbackInfoReturnable<Object> cir) {
        if (!SkyModule.isActive()) return;
        try {
            // keep vanilla fog when underwater / in lava / in powder snow
            var sub = MinecraftClient.getInstance().gameRenderer.getCamera().getSubmersionType();
            if (!sub.name().equals("NONE")) return;
        } catch (Throwable t) {
            return;
        }
        Object v = cir.getReturnValue();
        if (v instanceof Vector4f f) {
            float[] c = SkyModule.tint(Math.max(f.x, Math.max(f.y, f.z)));
            cir.setReturnValue(new Vector4f(c[0], c[1], c[2], f.w));
        } else if (v instanceof Vec3d vec) {
            float[] c = SkyModule.tint((float) Math.max(vec.x, Math.max(vec.y, vec.z)));
            cir.setReturnValue(new Vec3d(c[0], c[1], c[2]));
        }
    }
}
