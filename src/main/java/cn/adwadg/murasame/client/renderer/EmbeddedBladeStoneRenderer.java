package cn.adwadg.murasame.client.renderer;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.client.renderer.util.BladeRenderState;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class EmbeddedBladeStoneRenderer implements BlockEntityRenderer<EmbeddedBladeStoneEntity> {

    private static final ResourceLocation MODEL = Murasame.prefix("models/murasame/murasamemaru.obj");
    private static final ResourceLocation TEXTURE = Murasame.prefix("models/murasame/murasamemaru.png");
    private static final float MODEL_SCALE = 0.00635F;

    public EmbeddedBladeStoneRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EmbeddedBladeStoneEntity entity, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
        Level level = entity.getLevel();
        if (level == null || !entity.shouldRenderBlade()) {
            return;
        }
        ItemStack blade = entity.getRenderBlade();
        if (blade.isEmpty()) {
            return;
        }

        int light = LightTexture.pack(
                level.getBrightness(LightLayer.BLOCK, entity.getBlockPos().above()),
                level.getBrightness(LightLayer.SKY, entity.getBlockPos().above()));

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 1.8, 0.5);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90));
            poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
            var model = BladeModelManager.getInstance().getModel(MODEL);
            BladeRenderState.renderOverrided(blade, model, "blade", TEXTURE, poseStack, buffer, light);
            BladeRenderState.renderOverridedLuminous(blade, model, "blade_luminous", TEXTURE, poseStack, buffer, light);
        } finally {
            BladeRenderState.resetCol();
            poseStack.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(EmbeddedBladeStoneEntity entity) {
        return true;
    }
}
