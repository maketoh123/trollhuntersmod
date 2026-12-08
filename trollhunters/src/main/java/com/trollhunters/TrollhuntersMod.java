package com.trollhunters;

import com.trollhunters.logic.TransformationHandler;
import com.trollhunters.network.TransformPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(TrollhuntersMod.MODID)
public class TrollhuntersMod {
    public static final String MODID = "trollhunters";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public TrollhuntersMod(IEventBus modBus) {
        ModArmorMaterials.MATERIALS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModItems.TABS.register(modBus);
        modBus.addListener(this::registerPayloads);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TransformPayload.TYPE, TransformPayload.CODEC, (payload, ctx) -> {
            if (ctx.player() instanceof ServerPlayer sp) TransformationHandler.toggle(sp);
        });
    }
}
