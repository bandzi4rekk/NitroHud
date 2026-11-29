package pl.nitromod.module.world;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.entity.Entity;
import pl.nitromod.NitroMod;
import pl.nitromod.module.Module;
import pl.nitromod.module.ModuleOption;
import pl.nitromod.util.FakeEntities;

import java.util.*;

/**
 * When you kill a player: a body stays on the ground with a sword stuck in it (+ optional lightning).
 * Everything is client-side only - other players do not see it.
 */
public class KillEffectModule extends Module {
    private static KillEffectModule instance;
    private static long tick = 0;
    private static final Map<LivingEntity, Long> TARGETS = new IdentityHashMap<>();

    private record Pending(PlayerEntity victim, GameProfile profile, double x, double y, double z, float yaw,
                           ItemStack head, ItemStack chest, ItemStack legs, ItemStack feet, long created) {}
    private record Spawned(List<Entity> entities, long expires) {}

    private final List<Pending> pending = new ArrayList<>();
    private final List<Spawned> spawned = new ArrayList<>();
    private ClientWorld lastWorld;

    private final ModuleOption sword = addOption(new ModuleOption("Sword", new String[]{"Iron", "Diamond", "Netherite", "Gold"}, 1));
    private final ModuleOption lifetime = addOption(new ModuleOption("Lifetime", new String[]{"10s", "30s", "60s", "Forever"}, 1));
    private final ModuleOption lightning = addOption(new ModuleOption("Lightning", new String[]{"On", "Off"}, 0));

    public KillEffectModule() {
        super("Kill Effect", "Body + sword on the ground after a kill", false);
        instance = this;
    }

    public static void onAttack(LivingEntity target) {
        if (instance == null || !instance.isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (target instanceof PlayerEntity && target != mc.player && !(target instanceof CorpseEntity)) {
            TARGETS.put(target, tick);
        }
    }

    @Override
    public void onTick() {
        tick++;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientWorld w = mc.world;
        if (w == null) { clearAll(); return; }
        if (w != lastWorld) { clearAll(); lastWorld = w; }

        Iterator<Map.Entry<LivingEntity, Long>> it = TARGETS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<LivingEntity, Long> en = it.next();
            LivingEntity t = en.getKey();
            if (tick - en.getValue() > 100) { it.remove(); continue; }
            if (t.getHealth() <= 0f && t instanceof PlayerEntity p) {
                pending.add(new Pending(p, p.getGameProfile(), p.getX(), p.getY(), p.getZ(), p.getYaw(),
                        p.getEquippedStack(EquipmentSlot.HEAD).copy(), p.getEquippedStack(EquipmentSlot.CHEST).copy(),
                        p.getEquippedStack(EquipmentSlot.LEGS).copy(), p.getEquippedStack(EquipmentSlot.FEET).copy(), tick));
                it.remove();
            }
        }

        Iterator<Pending> pi = pending.iterator();
        while (pi.hasNext()) {
            Pending p = pi.next();
            // wait until vanilla finished the death animation and removed the real player entity
            if (p.victim().isRemoved() || tick - p.created() > 40) {
                pi.remove();
                spawn(w, p);
            }
        }

        Iterator<Spawned> si = spawned.iterator();
        while (si.hasNext()) {
            Spawned s = si.next();
            if (tick >= s.expires()) { removeAll(w, s); si.remove(); }
        }
    }

    private void spawn(ClientWorld w, Pending p) {
        try {
            List<Entity> list = new ArrayList<>();

            CorpseEntity c = new CorpseEntity(w, p.profile());
            c.setId(FakeEntities.nextId());
            c.refreshPositionAndAngles(p.x(), p.y(), p.z(), p.yaw(), 0f);
            c.setYaw(p.yaw());
            c.bodyYaw = c.prevBodyYaw = c.headYaw = c.prevHeadYaw = p.yaw();
            c.setHealth(0f);
            c.deathTime = 20; // fully fallen over
            c.equipStack(EquipmentSlot.HEAD, p.head());
            c.equipStack(EquipmentSlot.CHEST, p.chest());
            c.equipStack(EquipmentSlot.LEGS, p.legs());
            c.equipStack(EquipmentSlot.FEET, p.feet());
            w.addEntity(c);
            list.add(c);

            // The body falls towards the victim's left side; put the sword in the middle of the torso.
            double rad = Math.toRadians(p.yaw());
            double sx = p.x() + Math.cos(rad) * 1.05;
            double sz = p.z() + Math.sin(rad) * 1.05;
            Entity sw = makeSword(w);
            if (sw != null) {
                sw.refreshPositionAndAngles(sx, p.y() + 1.2, sz, p.yaw(), 0f);
                sw.setId(FakeEntities.nextId());
                w.addEntity(sw);
                list.add(sw);
            }

            long ttl = switch (lifetime.get()) { case 0 -> 200L; case 1 -> 600L; case 2 -> 1200L; default -> Long.MAX_VALUE; };
            spawned.add(new Spawned(list, ttl == Long.MAX_VALUE ? ttl : tick + ttl));

            if (lightning.get() == 0) LightningModule.strike(w, p.x(), p.y(), p.z());
        } catch (Throwable t) {
            NitroMod.LOGGER.error("Kill effect failed", t);
        }
    }

    private Entity makeSword(ClientWorld w) {
        try {
            Item item = switch (sword.get()) {
                case 0 -> Items.IRON_SWORD;
                case 1 -> Items.DIAMOND_SWORD;
                case 2 -> Items.NETHERITE_SWORD;
                default -> Items.GOLDEN_SWORD;
            };
            DisplayEntity.ItemDisplayEntity d = new DisplayEntity.ItemDisplayEntity(EntityType.ITEM_DISPLAY, w);
            NbtCompound nbt = new NbtCompound();
            NbtCompound stack = new NbtCompound();
            stack.putString("id", Registries.ITEM.getId(item).toString());
            stack.putInt("count", 1);
            nbt.put("item", stack);
            nbt.putString("item_display", "fixed");
            NbtCompound tr = new NbtCompound();
            tr.put("translation", floats(0f, 0f, 0f));
            tr.put("scale", floats(1.6f, 1.6f, 1.6f));
            // rotate the sprite so the blade tip points straight down
            tr.put("left_rotation", floats(0f, 0f, -0.92388f, 0.38268f));
            tr.put("right_rotation", floats(0f, 0f, 0f, 1f));
            nbt.put("transformation", tr);
            d.readNbt(nbt); // note: this resets the position, so it is set after this call
            return d;
        } catch (Throwable t) {
            NitroMod.LOGGER.error("Sword entity failed", t);
            return null;
        }
    }

    private static NbtList floats(float... v) {
        NbtList l = new NbtList();
        for (float f : v) l.add(NbtFloat.of(f));
        return l;
    }

    private void removeAll(ClientWorld w, Spawned s) {
        for (Entity e : s.entities()) {
            try { w.removeEntity(e.getId(), Entity.RemovalReason.DISCARDED); } catch (Throwable ignored) {}
        }
    }

    private void clearAll() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) for (Spawned s : spawned) removeAll(mc.world, s);
        spawned.clear();
        pending.clear();
        TARGETS.clear();
    }

    @Override
    public void onDisable() { clearAll(); }
}
