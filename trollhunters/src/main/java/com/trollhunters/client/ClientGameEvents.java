package com.trollhunters.client;

import com.mojang.math.Axis;
import com.trollhunters.TrollhuntersMod;
import com.trollhunters.item.TrollhunterSwordItem;
import com.trollhunters.network.TransformPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = TrollhuntersMod.MODID, value = Dist.CLIENT)
public final class ClientGameEvents {

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        while (ClientModEvents.TRANSFORM_KEY.consumeClick())
            PacketDistributor.sendToServer(new TransformPayload());
        mc.level.players().forEach(DrawAnimation::update);
    }

    /** Primera persona: la mano sube desde abajo/atrás al agarrar la espada. */
    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || e.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(e.getItemStack().getItem() instanceof TrollhunterSwordItem)) return;
        float t = DrawAnimation.progress(mc.player, e.getPartialTick());
        if (t >= 1F) return;
        float inv = (1F - t) * (1F - t);
        var ps = e.getPoseStack();
        ps.translate(0.55F * inv, -0.9F * inv, -0.15F * inv);
        ps.mulPose(Axis.ZP.rotationDegrees(-35F * inv));
        ps.mulPose(Axis.XP.rotationDegrees(-60F * inv));
    }
}
