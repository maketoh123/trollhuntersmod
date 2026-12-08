package com.trollhunters.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.trollhunters.TrollhuntersMod;
import com.trollhunters.item.TrollhunterArmorItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Detalles celestes luminosos de la armadura (brillan en la oscuridad). */
public class TrollhunterGlowLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation GLOW1 = TrollhuntersMod.id("textures/models/armor/trollhunter_glow_1.png");
    private static final ResourceLocation GLOW2 = TrollhuntersMod.id("textures/models/armor/trollhunter_glow_2.png");
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public TrollhunterGlowLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        float pulse = 0.75F + 0.25F * (float) Math.sin((p.tickCount + partialTick) * 0.15F);
        int c = 0xFF000000 | ((int) (255 * pulse) << 16) | ((int) (255 * pulse) << 8) | (int) (255 * pulse);
        for (EquipmentSlot slot : SLOTS) {
            ItemStack st = p.getItemBySlot(slot);
            if (!(st.getItem() instanceof TrollhunterArmorItem)) continue;
            HumanoidModel<LivingEntity> m = ClientModels.armorModel(slot);
            getParentModel().copyPropertiesTo((HumanoidModel) m);
            m.setAllVisible(false);
            switch (slot) {
                case HEAD -> { m.head.visible = true; m.hat.visible = true; }
                case CHEST -> { m.body.visible = true; m.rightArm.visible = true; m.leftArm.visible = true; }
                case LEGS -> { m.body.visible = true; m.rightLeg.visible = true; m.leftLeg.visible = true; }
                default -> { m.rightLeg.visible = true; m.leftLeg.visible = true; }
            }
            m.renderToBuffer(ps, buf.getBuffer(RenderType.eyes(slot == EquipmentSlot.LEGS ? GLOW2 : GLOW1)),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, c);
        }
    }
}
