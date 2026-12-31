package com.oscarways.hiredhands.client;

import com.oscarways.hiredhands.entity.Mercenario;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

/** Se dibuja como un jugador (modelo ancho) con una de las skins medievales del mod (textures/entity/mercenario). */
public class MercenarioRenderer extends HumanoidMobRenderer<Mercenario, PlayerModel<Mercenario>> {
    private static final ResourceLocation[] SKINS = new ResourceLocation[Mercenario.NUM_SKINS];

    static {
        for (int i = 0; i < SKINS.length; i++) {
            SKINS[i] = ResourceLocation.fromNamespaceAndPath(com.oscarways.hiredhands.HiredHands.MODID,
                    "textures/entity/mercenario/skin_" + i + ".png");
        }
    }

    public MercenarioRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()));
    }

    /** Metido en la mina no se ve (ni él ni su equipo). */
    @Override
    public boolean shouldRender(Mercenario entity, net.minecraft.client.renderer.culling.Frustum culler,
            double camX, double camY, double camZ) {
        return !entity.enExpedicion() && super.shouldRender(entity, culler, camX, camY, camZ);
    }

    @Override
    public void render(Mercenario entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        this.model.rightArmPose = pose(entity, HumanoidArm.RIGHT);
        this.model.leftArmPose = pose(entity, HumanoidArm.LEFT);
        super.render(entity, yaw, partialTicks, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Mercenario entity) {
        return SKINS[Math.floorMod(entity.getSkin(), SKINS.length)];
    }

    private static HumanoidModel.ArmPose pose(Mercenario mob, HumanoidArm arm) {
        boolean principal = mob.getMainArm() == arm;
        ItemStack item = mob.getItemInHand(principal ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        if (principal && mob.isAggressive() && item.getItem() instanceof BowItem) {
            return HumanoidModel.ArmPose.BOW_AND_ARROW;
        }
        if (principal && mob.isAggressive() && com.oscarways.hiredhands.compat.Armas.esArma(item)) {
            return HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }
        return item.isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
    }
}
