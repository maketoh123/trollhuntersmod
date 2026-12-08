package com.trollhunters.item;

import com.trollhunters.logic.TransformationHandler;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Amuleto de Merlín: se coloca en la ranura "amulet" de Curios. */
public class AmuletItem extends Item implements ICurioItem {
    public AmuletItem(Properties props) { super(props); }

    @Override public boolean isFoil(ItemStack stack) { return true; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.trollhunters.amulet_of_merlin.desc").withStyle(ChatFormatting.AQUA));
        tip.add(Component.translatable("item.trollhunters.amulet_of_merlin.desc2",
                Component.keybind("key.trollhunters.transform")).withStyle(ChatFormatting.GRAY));
    }

    @Override public boolean canEquipFromUse(SlotContext ctx, ItemStack stack) { return true; }

    @Override
    public void onEquip(SlotContext ctx, ItemStack prev, ItemStack stack) {
        var e = ctx.entity();
        if (!e.level().isClientSide)
            e.level().playSound(null, e.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.3F);
    }

    @Override
    public void onUnequip(SlotContext ctx, ItemStack newStack, ItemStack stack) {
        if (ctx.entity() instanceof ServerPlayer sp && TransformationHandler.isTransformed(sp)
                && !newStack.is(this)) TransformationHandler.detransform(sp);
    }
}
