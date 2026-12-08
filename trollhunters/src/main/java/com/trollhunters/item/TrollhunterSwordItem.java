package com.trollhunters.item;

import com.trollhunters.ModTiers;
import com.trollhunters.client.DrawAnimation;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.joml.Vector3f;

public class TrollhunterSwordItem extends SwordItem {
    private static final DustParticleOptions BLUE = new DustParticleOptions(new Vector3f(0.45F, 0.88F, 1F), 0.9F);

    public TrollhunterSwordItem() {
        super(ModTiers.TROLLHUNTER, new Item.Properties()
                .attributes(SwordItem.createAttributes(ModTiers.TROLLHUNTER, 4, -2.2F))
                .rarity(Rarity.EPIC).fireResistant());
    }

    /** Brillo mágico azul (aura de encantamiento + partículas). */
    @Override public boolean isFoil(ItemStack stack) { return true; }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (target.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY(0.6), target.getZ(), 14, 0.3, 0.4, 0.3, 0.2);
            sl.sendParticles(BLUE, target.getX(), target.getY(0.6), target.getZ(), 10, 0.3, 0.4, 0.3, 0.0);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide && selected && entity.tickCount % 4 == 0) {
            double a = entity.getYRot() * Math.PI / 180.0;
            level.addParticle(BLUE, entity.getX() - Math.sin(a) * 0.7 + (level.random.nextDouble() - 0.5) * 0.3,
                    entity.getY() + 1.0 + level.random.nextDouble() * 0.5,
                    entity.getZ() + Math.cos(a) * 0.7 + (level.random.nextDouble() - 0.5) * 0.3, 0, 0.02, 0);
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand hand, ItemStack s) {
                return DrawAnimation.armPose(e); // animación de agarre (3ª persona)
            }
        });
    }
}
