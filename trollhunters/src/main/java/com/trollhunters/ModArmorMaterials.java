package com.trollhunters;

import java.util.EnumMap;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModArmorMaterials {
    public static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, TrollhuntersMod.MODID);

    public static final Holder<ArmorMaterial> TROLLHUNTER = MATERIALS.register("trollhunter", () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), m -> {
                m.put(ArmorItem.Type.BOOTS, 4);
                m.put(ArmorItem.Type.LEGGINGS, 7);
                m.put(ArmorItem.Type.CHESTPLATE, 9);
                m.put(ArmorItem.Type.HELMET, 4);
                m.put(ArmorItem.Type.BODY, 11);
            }),
            25, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(Items.NETHERITE_INGOT),
            // texturas: textures/models/armor/trollhunter_layer_1.png / _layer_2.png
            List.of(new ArmorMaterial.Layer(TrollhuntersMod.id("trollhunter"))),
            3.0F, 0.1F));
}
