package cn.adwadg.murasame.client.renderer;

import cn.adwadg.murasame.Entities.EntityMurasameSoul;
import cn.adwadg.murasame.client.model.ModModelLayers;
import cn.adwadg.murasame.client.model.QPlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

public class MurasameSoulRenderer extends MobRenderer<EntityMurasameSoul, HumanoidRenderState, QPlayerModel<HumanoidRenderState>> {
    public MurasameSoulRenderer(EntityRendererProvider.Context context) {
        super(context, new QPlayerModel<>(context.bakeLayer(ModModelLayers.Q_PLAYER)), 0.5F);
    }

    @Override
    public HumanoidRenderState createRenderState() {
        return new HumanoidRenderState();
    }

    @Override
    public Identifier getTextureLocation(HumanoidRenderState state) {
        return Identifier.fromNamespaceAndPath("murasame", "textures/entity/murasame_soul/default.png");
    }
}
