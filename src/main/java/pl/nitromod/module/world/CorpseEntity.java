package pl.nitromod.module.world;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;

/** Client-only dead player body. tick() does nothing, so vanilla never removes it. */
public class CorpseEntity extends OtherClientPlayerEntity {
    public CorpseEntity(ClientWorld world, GameProfile profile) {
        super(world, profile);
    }

    @Override
    public void tick() {
        // intentionally empty
    }
}
