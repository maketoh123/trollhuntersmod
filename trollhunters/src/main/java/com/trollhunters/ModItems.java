package com.trollhunters;

import com.trollhunters.item.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TrollhuntersMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TrollhuntersMod.MODID);

    public static final DeferredItem<AmuletItem> AMULET = ITEMS.register("amulet_of_merlin",
            () -> new AmuletItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final DeferredItem<TrollhunterArmorItem> HELMET = ITEMS.register("trollhunter_helmet",
            () -> new TrollhunterArmorItem(ArmorItem.Type.HELMET));
    public static final DeferredItem<TrollhunterArmorItem> CHESTPLATE = ITEMS.register("trollhunter_chestplate",
            () -> new TrollhunterArmorItem(ArmorItem.Type.CHESTPLATE));
    public static final DeferredItem<TrollhunterArmorItem> LEGGINGS = ITEMS.register("trollhunter_leggings",
            () -> new TrollhunterArmorItem(ArmorItem.Type.LEGGINGS));
    public static final DeferredItem<TrollhunterArmorItem> BOOTS = ITEMS.register("trollhunter_boots",
            () -> new TrollhunterArmorItem(ArmorItem.Type.BOOTS));

    public static final DeferredItem<TrollhunterSwordItem> SWORD = ITEMS.register("trollhunter_sword",
            TrollhunterSwordItem::new);

    public static Item armorFor(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> HELMET.get();
            case CHEST -> CHESTPLATE.get();
            case LEGS -> LEGGINGS.get();
            default -> BOOTS.get();
        };
    }

    public static final java.util.function.Supplier<CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.trollhunters"))
                    .icon(() -> new ItemStack(AMULET.get()))
                    .displayItems((params, out) -> {
                        out.accept(AMULET.get());
                        out.accept(HELMET.get());
                        out.accept(CHESTPLATE.get());
                        out.accept(LEGGINGS.get());
                        out.accept(BOOTS.get());
                        out.accept(SWORD.get());
                    }).build());
}
