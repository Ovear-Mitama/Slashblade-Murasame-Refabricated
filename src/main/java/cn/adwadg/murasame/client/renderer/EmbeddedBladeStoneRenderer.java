package cn.adwadg.murasame.client.renderer;

import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mods.flammpfeil.slashblade.client.renderer.model.BladeModelManager;
import mods.flammpfeil.slashblade.client.renderer.special.BladeBaseRenderer;
import mods.flammpfeil.slashblade.client.renderer.util.BladeRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class EmbeddedBladeStoneRenderer implements BlockEntityRenderer<EmbeddedBladeStoneEntity, EmbeddedBladeStoneRenderer.State> {

    private static final Identifier MODEL = Murasame.prefix("models/murasame/murasamemaru.obj");
    private static final Identifier TEXTURE = Murasame.prefix("models/murasame/murasamemaru.png");
    private static final float MODEL_SCALE = 0.00635F;

    public static class State extends BlockEntityRenderState {
        public ItemStack blade = ItemStack.EMPTY;
    }

    public EmbeddedBladeStoneRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(EmbeddedBladeStoneEntity entity, State state, float partialTick,
                                   Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(entity, state, crumblingOverlay);
        state.blade = entity.shouldRenderBlade() ? entity.getRenderBlade() : ItemStack.EMPTY;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraRenderState) {
        if (state.blade.isEmpty()) {
            return;
        }

        var bladeState = BladeBaseRenderer.createBladeItemRenderState(state.blade);
        var model = BladeModelManager.getInstance().getModel(MODEL);

        poseStack.pushPose();
        try {
            poseStack.translate(0.5, 1.8, 0.5);
            poseStack.mulPose(Axis.ZP.rotationDegrees(90));
            poseStack.scale(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
            BladeRenderState.renderOverrided(bladeState, model, "blade", TEXTURE, poseStack, collector, state.lightCoords);
            BladeRenderState.renderOverridedLuminous(bladeState, model, "blade_luminous", TEXTURE, poseStack, collector, state.lightCoords);
        } finally {
            BladeRenderState.resetCol();
            poseStack.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }
}
