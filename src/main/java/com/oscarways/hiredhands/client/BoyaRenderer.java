package com.oscarways.hiredhands.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.oscarways.hiredhands.entity.Boya;
import com.oscarways.hiredhands.entity.Mercenario;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;

/** Dibuja la boya y el sedal hasta la mano del pescador, igual que el corcho de la caña de un jugador. */
public class BoyaRenderer extends EntityRenderer<Boya> {
    private static final ResourceLocation TEXTURA = ResourceLocation.withDefaultNamespace("textures/entity/fishing_hook.png");
    private static final RenderType TIPO = RenderType.entityCutout(TEXTURA);

    public BoyaRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Boya entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.pushPose();
        poseStack.scale(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        VertexConsumer quad = buffers.getBuffer(TIPO);
        PoseStack.Pose pose = poseStack.last();
        vertice(quad, pose, light, 0.0F, 0, 0, 1);
        vertice(quad, pose, light, 1.0F, 0, 1, 1);
        vertice(quad, pose, light, 1.0F, 1, 1, 0);
        vertice(quad, pose, light, 0.0F, 1, 0, 0);
        poseStack.popPose();
        Mercenario dueno = entity.getDueno();
        if (dueno != null) {
            Vec3 d = mano(dueno, partialTicks).subtract(entity.getPosition(partialTicks).add(0.0, 0.25, 0.0));
            VertexConsumer linea = buffers.getBuffer(RenderType.lineStrip());
            for (int i = 0; i <= 16; i++) {
                sedal((float) d.x, (float) d.y, (float) d.z, linea, poseStack.last(), i / 16.0F, (i + 1) / 16.0F);
            }
        }
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Boya entity) {
        return TEXTURA;
    }

    @Override
    public boolean shouldRender(Boya entity, Frustum culler, double camX, double camY, double camZ) {
        return true;
    }

    /** Punta de la caña: delante y a un lado del pescador, a la altura de la mano (como en tercera persona). */
    private static Vec3 mano(Mercenario m, float partialTicks) {
        int lado = m.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        float rot = Mth.lerp(partialTicks, m.yBodyRotO, m.yBodyRot) * (float) (Math.PI / 180.0);
        double sin = Mth.sin(rot);
        double cos = Mth.cos(rot);
        double derecha = lado * 0.35;
        double adelante = 0.8;
        return m.getEyePosition(partialTicks).add(-cos * derecha - sin * adelante, -0.45, -sin * derecha + cos * adelante);
    }

    private static void vertice(VertexConsumer buffer, PoseStack.Pose pose, int luz, float x, int y, int u, int v) {
        buffer.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(luz)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void sedal(float xa, float ya, float za, VertexConsumer buffer, PoseStack.Pose pose, float a, float sig) {
        float x = xa * a;
        float y = ya * (a * a + a) * 0.5F + 0.25F;
        float z = za * a;
        float nx = xa * sig - x;
        float ny = ya * (sig * sig + sig) * 0.5F + 0.25F - y;
        float nz = za * sig - z;
        float largo = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        buffer.addVertex(pose, x, y, z).setColor(-16777216).setNormal(pose, nx / largo, ny / largo, nz / largo);
    }
}
