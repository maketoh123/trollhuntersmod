package com.trollhunters.client;

import com.trollhunters.item.TrollhunterSwordItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Controla la animación de "agarrar la espada de la espalda". */
public final class DrawAnimation {
    public static final float DURATION = 10F; // ticks
    private static final Map<UUID, Integer> START = new HashMap<>();
    private static final Map<UUID, Boolean> HOLDING = new HashMap<>();

    private DrawAnimation() {}

    public static void update(Player p) {
        boolean holding = p.getMainHandItem().getItem() instanceof TrollhunterSwordItem;
        boolean was = HOLDING.getOrDefault(p.getUUID(), false);
        if (holding && !was) {
            START.put(p.getUUID(), p.tickCount);
            p.level().playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_IRON.value(),
                    SoundSource.PLAYERS, 1.0F, 1.5F, false);
            p.level().playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.8F, 1.6F, false);
        }
        HOLDING.put(p.getUUID(), holding);
    }

    /** 0 → acaba de agarrarla, 1 → animación terminada. */
    public static float progress(LivingEntity e, float partial) {
        Integer s = START.get(e.getUUID());
        if (s == null) return 1F;
        return Mth.clamp((e.tickCount + partial - s) / DURATION, 0F, 1F);
    }

    /** Brazo en alto (mano detrás del hombro) y luego pose de guardia. */
    public static HumanoidModel.ArmPose armPose(LivingEntity e) {
        float t = progress(e, 0F);
        if (t >= 1F) return null;
        return t < 0.45F ? HumanoidModel.ArmPose.THROW_SPEAR : HumanoidModel.ArmPose.BLOCK;
    }
}
