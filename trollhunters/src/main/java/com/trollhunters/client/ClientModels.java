package com.trollhunters.client;

import com.trollhunters.TrollhuntersMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Modelos de armadura: humanoide + hombreras, cresta del yelmo, placa y gema pectoral. */
public final class ClientModels {
    public static final ModelLayerLocation OUTER = new ModelLayerLocation(TrollhuntersMod.id("trollhunter_outer"), "main");
    public static final ModelLayerLocation INNER = new ModelLayerLocation(TrollhuntersMod.id("trollhunter_inner"), "main");
    private static final Map<ModelLayerLocation, HumanoidModel<LivingEntity>> CACHE = new HashMap<>();

    private ClientModels() {}

    public static LayerDefinition createOuter() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.0F), 0F);
        PartDefinition root = mesh.getRoot();
        // Cresta del yelmo (UV 26,32)
        root.getChild("head").addOrReplaceChild("crest", CubeListBuilder.create().texOffs(26, 32)
                .addBox(-0.5F, -11F, -5F, 1, 3, 10), PartPose.ZERO);
        // Hombreras robustas (UV 0,32 – la izquierda se refleja)
        root.getChild("right_arm").addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(0, 32)
                .addBox(-4.5F, -4.5F, -3.5F, 6, 3, 7), PartPose.ZERO);
        root.getChild("left_arm").addOrReplaceChild("pauldron", CubeListBuilder.create().texOffs(0, 32).mirror()
                .addBox(-1.5F, -4.5F, -3.5F, 6, 3, 7), PartPose.ZERO);
        // Placa pectoral (UV 0,56) y gema luminosa (UV 48,32)
        root.getChild("body").addOrReplaceChild("plate", CubeListBuilder.create().texOffs(0, 56)
                .addBox(-3.5F, 1F, -3.6F, 7, 5, 1), PartPose.ZERO);
        root.getChild("body").addOrReplaceChild("gem", CubeListBuilder.create().texOffs(48, 32)
                .addBox(-1.5F, 2.5F, -3.9F, 3, 3, 1), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition createInner() {
        return LayerDefinition.create(HumanoidModel.createMesh(new CubeDeformation(0.5F), 0F), 64, 64);
    }

    public static HumanoidModel<LivingEntity> armorModel(EquipmentSlot slot) {
        ModelLayerLocation loc = slot == EquipmentSlot.LEGS ? INNER : OUTER;
        return CACHE.computeIfAbsent(loc, l -> new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(l)));
    }

    public static void clearCache() { CACHE.clear(); }
}
