package com.trollhunters.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.trollhunters.ModItems;
import com.trollhunters.item.TrollhunterArmorItem;
import com.trollhunters.item.TrollhunterSwordItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Dibuja la espada del Cazatroles en la espalda cuando no se lleva en la mano. */
public class SwordBackLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static ItemStack display;

    public SwordBackLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(p.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof TrollhunterArmorItem)) return;
        if (p.getMainHandItem().getItem() instanceof TrollhunterSwordItem
                || p.getOffhandItem().getItem() instanceof TrollhunterSwordItem) return;
        if (display == null) display = new ItemStack(ModItems.SWORD.get());

        ps.pushPose();
        getParentModel().body.translateAndRotate(ps);   // sigue el torso (agacharse, girar…)
        ps.translate(0.0F, 0.38F, 0.2F);                 // detrás de la espalda
        ps.scale(0.95F, 0.95F, 0.95F);                   // empuñadura sobre el hombro, punta hacia la cadera
        Minecraft.getInstance().getItemRenderer().renderStatic(display, ItemDisplayContext.NONE, light,
                OverlayTexture.NO_OVERLAY, ps, buf, p.level(), p.getId());
        ps.popPose();
    }
}
