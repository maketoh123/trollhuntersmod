package com.trollhunters.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.trollhunters.ModItems;
import com.trollhunters.TrollhuntersMod;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.client.resources.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@EventBusSubscriber(modid = TrollhuntersMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    /** Tecla por defecto: V. Se cambia en Opciones > Controles > Trollhunters. */
    public static final KeyMapping TRANSFORM_KEY = new KeyMapping("key.trollhunters.transform",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_V, "key.categories.trollhunters");

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) { e.register(TRANSFORM_KEY); }

    @SubscribeEvent
    public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(ClientModels.OUTER, ClientModels::createOuter);
        e.registerLayerDefinition(ClientModels.INNER, ClientModels::createInner);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers e) {
        for (PlayerSkin.Model skin : e.getSkins()) {
            if (e.getSkin(skin) instanceof PlayerRenderer pr) {
                pr.addLayer(new SwordBackLayer(pr));
                pr.addLayer(new TrollhunterGlowLayer(pr));
            }
        }
    }

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((ResourceManagerReloadListener) rm -> ClientModels.clearCache());
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent e) {
        e.enqueueWork(() -> CuriosRendererRegistry.register(ModItems.AMULET.get(), AmuletCurioRenderer::new));
    }
}
