package com.trollhunters.item;

import com.trollhunters.ModArmorMaterials;
import com.trollhunters.client.ClientModels;
import java.util.function.Consumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class TrollhunterArmorItem extends ArmorItem {
    public TrollhunterArmorItem(ArmorItem.Type type) {
        super(ModArmorMaterials.TROLLHUNTER, type,
                new Item.Properties().durability(type.getDurability(70)).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity e, ItemStack s, EquipmentSlot slot,
                                                          HumanoidModel<?> original) {
                return ClientModels.armorModel(slot); // modelo con hombreras, cresta y gema
            }
        });
    }
}
