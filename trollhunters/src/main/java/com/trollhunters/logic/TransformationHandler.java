package com.trollhunters.logic;

import com.trollhunters.ModItems;
import com.trollhunters.TrollhuntersMod;
import com.trollhunters.item.TrollhunterArmorItem;
import com.trollhunters.item.TrollhunterSwordItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Secuencia de transformación (90 ticks = 4,5 s):
 *  0-25  el jugador se eleva girando, círculo mágico + espiral de luz azul claro
 *  15    aparecen las botas   28 grebas   41 peto+hombreras+guanteletes   54 yelmo
 *  64    aparece la espada del Cazatroles
 *  70-90 desciende suavemente; destello final
 */
@EventBusSubscriber(modid = TrollhuntersMod.MODID)
public final class TransformationHandler {
    private static final String KEY = "Trollhunter", F_ON = "Transformed", F_TICKS = "Ticks",
            F_Y = "StartY", F_SAVED = "SavedArmor", BOUND = "TrollhunterBound";
    private static final int TOTAL = 90, SWORD_AT = 64;
    private static final EquipmentSlot[] ORDER = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    private static final int[] EQUIP_AT = {15, 28, 41, 54};
    private static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.45F, 0.88F, 1F), 1.3F);

    private TransformationHandler() {}

    // ------------------------------------------------------------ estado
    private static CompoundTag data(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(KEY)) root.put(KEY, new CompoundTag());
        return root.getCompound(KEY);
    }
    public static boolean isTransformed(ServerPlayer p) { return data(p).getBoolean(F_ON); }
    public static boolean isTransforming(ServerPlayer p) { return data(p).getInt(F_TICKS) > 0; }

    private static boolean hasAmulet(ServerPlayer p) {
        return CuriosApi.getCuriosInventory(p)
                .flatMap(inv -> inv.findFirstCurio(ModItems.AMULET.get())).isPresent();
    }

    private static void mark(ItemStack s) {
        s.set(DataComponents.CUSTOM_DATA, CustomData.EMPTY.update(t -> t.putBoolean(BOUND, true)));
    }
    private static boolean isBound(ItemStack s) {
        return !s.isEmpty() && s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).contains(BOUND);
    }

    // ------------------------------------------------------------ tecla
    public static void toggle(ServerPlayer p) {
        if (isTransforming(p) || p.isSpectator() || p.isPassenger() || p.isSleeping() || !p.isAlive()) return;
        if (isTransformed(p)) { detransform(p); return; }
        if (!hasAmulet(p)) {
            p.displayClientMessage(Component.translatable("message.trollhunters.need_amulet"), true);
            return;
        }
        CompoundTag d = data(p);
        saveArmor(p, d);
        d.putDouble(F_Y, p.getY());
        d.putInt(F_TICKS, 1);
        p.setNoGravity(true);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, TOTAL + 20, 4, false, false, false));
        ServerLevel l = p.serverLevel();
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2F, 1.6F);
        l.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5F, 0.8F);
    }

    // ------------------------------------------------------------ tick
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (!p.getPersistentData().contains(KEY)) return;
        CompoundTag d = data(p);
        int t = d.getInt(F_TICKS);
        if (t > 0) { tickTransform(p, d, t); return; }
        if (d.getBoolean(F_ON)) {
            if (p.tickCount % 5 == 0)
                p.serverLevel().sendParticles(BLUE, p.getX(), p.getY() + 1.0, p.getZ(), 2, 0.35, 0.7, 0.35, 0);
            if (p.tickCount % 20 == 0) {
                if (!(p.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof TrollhunterArmorItem)) {
                    cleanup(p, d);                    // el peto desapareció (muerte, etc.)
                } else if (!hasAmulet(p)) {
                    detransform(p);                   // se retiró el amuleto
                }
            }
        }
    }

    private static double ease(double x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
    private static double height(int t) {
        if (t < 25) return 1.8 * ease(t / 25.0);
        if (t < 70) return 1.8;
        return 1.8 * (1 - ease((t - 70) / 20.0));
    }

    private static void tickTransform(ServerPlayer p, CompoundTag d, int t) {
        if (!p.isAlive()) { d.putInt(F_TICKS, 0); p.setNoGravity(false); return; }
        ServerLevel l = p.serverLevel();
        double sy = d.getDouble(F_Y);

        // elevación + giro lento (se fuerza la posición cada tick)
        double target = sy + height(t);
        double dy = target - p.getY();
        double ny = l.noCollision(p, p.getBoundingBox().move(0, dy, 0)) ? target : p.getY();
        p.connection.teleport(p.getX(), ny, p.getZ(), p.getYRot() + 6F, p.getXRot());
        p.fallDistance = 0;

        // luces azul claro: círculo mágico, espiral ascendente y chispas
        double x = p.getX(), z = p.getZ();
        if (t < 78) {
            ring(l, x, sy + 0.05, z, 1.7, 22, t * 0.09);
            ring(l, x, sy + 0.05, z, 1.0, 12, -t * 0.12);
        }
        for (int i = 0; i < 3; i++) {
            double a = t * 0.35 + i * 2.094;
            double r = 0.9 + 0.25 * Math.sin(t * 0.2 + i);
            double yy = ny - 0.2 + ((t * 0.09 + i * 0.75) % 2.4);
            l.sendParticles(BLUE, x + Math.cos(a) * r, yy, z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
        l.sendParticles(ParticleTypes.END_ROD, x, ny + 1.0, z, 2, 0.5, 0.8, 0.5, 0.02);
        if (t % 3 == 0) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, ny + 1.0, z, 3, 0.6, 0.9, 0.6, 0.1);

        // piezas de armadura que van apareciendo
        for (int i = 0; i < 4; i++) if (t == EQUIP_AT[i]) equip(p, ORDER[i], i);
        if (t == SWORD_AT) giveSword(p);

        if (t >= TOTAL) { finish(p, d); return; }
        d.putInt(F_TICKS, t + 1);
    }

    private static void ring(ServerLevel l, double x, double y, double z, double r, int n, double rot) {
        for (int i = 0; i < n; i++) {
            double a = rot + i * 2 * Math.PI / n;
            l.sendParticles(BLUE, x + Math.cos(a) * r, y, z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }

    private static void burst(ServerLevel l, ServerPlayer p, double yOff, int n) {
        l.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + yOff, p.getZ(), n, 0.45, 0.35, 0.45, 0.15);
        l.sendParticles(BLUE, p.getX(), p.getY() + yOff, p.getZ(), n, 0.5, 0.4, 0.5, 0.0);
    }

    private static void equip(ServerPlayer p, EquipmentSlot slot, int index) {
        ItemStack st = new ItemStack(ModItems.armorFor(slot));
        mark(st);
        p.setItemSlot(slot, st);
        ServerLevel l = p.serverLevel();
        double[] heights = {0.2, 0.8, 1.2, 1.7};
        burst(l, p, heights[index], 26);
        l.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE.value(), SoundSource.PLAYERS, 1.2F, 1.0F + index * 0.1F);
        l.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.3F, 0.8F + index * 0.2F);
    }

    private static void giveSword(ServerPlayer p) {
        ItemStack sword = new ItemStack(ModItems.SWORD.get());
        mark(sword);
        Inventory inv = p.getInventory();
        if (inv.getItem(inv.selected).isEmpty()) inv.setItem(inv.selected, sword);
        else if (!inv.add(sword)) p.drop(sword, false);
        ServerLevel l = p.serverLevel();
        burst(l, p, 1.0, 30);
        l.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    private static void finish(ServerPlayer p, CompoundTag d) {
        for (int i = 0; i < 4; i++)
            if (!(p.getItemBySlot(ORDER[i]).getItem() instanceof TrollhunterArmorItem)) equip(p, ORDER[i], i);
        boolean hasSword = false;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++)
            if (p.getInventory().getItem(i).getItem() instanceof TrollhunterSwordItem) hasSword = true;
        if (!hasSword) giveSword(p);
        d.putInt(F_TICKS, 0);
        d.putBoolean(F_ON, true);
        p.setNoGravity(false);
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1.0, p.getZ(), 1, 0, 0, 0, 0);
        burst(l, p, 1.0, 50);
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.5F, 1.2F);
        l.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.5F, 1.6F);
    }

    // ------------------------------------------------------------ destransformar
    public static void detransform(ServerPlayer p) {
        CompoundTag d = data(p);
        ServerLevel l = p.serverLevel();
        burst(l, p, 1.0, 40);
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2F, 1.4F);
        cleanup(p, d);
    }

    private static void cleanup(ServerPlayer p, CompoundTag d) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (isBound(inv.getItem(i))) inv.setItem(i, ItemStack.EMPTY);
        restoreArmor(p, d);
        d.putBoolean(F_ON, false);
        d.putInt(F_TICKS, 0);
        p.setNoGravity(false);
    }

    private static void saveArmor(ServerPlayer p, CompoundTag d) {
        CompoundTag saved = new CompoundTag();
        for (EquipmentSlot s : ORDER) {
            ItemStack st = p.getItemBySlot(s);
            if (!st.isEmpty() && !isBound(st)) {
                saved.put(s.getName(), st.save(p.registryAccess()));
                p.setItemSlot(s, ItemStack.EMPTY);
            }
        }
        d.put(F_SAVED, saved);
    }

    private static void restoreArmor(ServerPlayer p, CompoundTag d) {
        if (!d.contains(F_SAVED)) return;
        CompoundTag saved = d.getCompound(F_SAVED);
        for (EquipmentSlot s : ORDER) {
            if (!saved.contains(s.getName())) continue;
            ItemStack st = ItemStack.parse(p.registryAccess(), saved.get(s.getName())).orElse(ItemStack.EMPTY);
            if (st.isEmpty()) continue;
            if (p.getItemBySlot(s).isEmpty()) p.setItemSlot(s, st);
            else if (!p.getInventory().add(st)) p.drop(st, false);
        }
        d.remove(F_SAVED);
    }

    // ------------------------------------------------------------ eventos de seguridad
    /** Los objetos de la transformación no se pueden tirar. */
    @SubscribeEvent
    public static void onToss(ItemTossEvent e) {
        if (isBound(e.getEntity().getItem())) e.setCanceled(true);
    }

    /** Al morir: no se dropean las piezas mágicas y se devuelve la armadura original. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.getPersistentData().contains(KEY)) return;
        e.getDrops().removeIf(ie -> isBound(ie.getItem()));
        CompoundTag d = data(p);
        if (d.contains(F_SAVED)) {
            CompoundTag saved = d.getCompound(F_SAVED);
            for (String k : saved.getAllKeys())
                ItemStack.parse(p.registryAccess(), saved.get(k)).ifPresent(st ->
                        e.getDrops().add(new ItemEntity(p.level(), p.getX(), p.getY(), p.getZ(), st)));
        }
        p.getPersistentData().remove(KEY);
        p.setNoGravity(false);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        if (e.isWasDeath()) e.getEntity().getPersistentData().remove(KEY);
    }

    /** Si el jugador se desconectó a mitad de la transformación, la completamos al entrar. */
    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getPersistentData().contains(KEY)) {
            CompoundTag d = data(p);
            if (d.getInt(F_TICKS) > 0) finish(p, d);
            else p.setNoGravity(false);
        }
    }
}
