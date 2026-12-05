package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Entities.EntityMurasameSoul;
import cn.adwadg.murasame.Murasame;
import cn.adwadg.murasame.TileEntity.BlockEntity.EmbeddedBladeStoneEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModEntities {

    public static final BlockEntityType<EmbeddedBladeStoneEntity> EMBEDDED_STONE_ENTITY = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Murasame.prefix("embedded_stone"),
            FabricBlockEntityTypeBuilder.create(EmbeddedBladeStoneEntity::new, ModBlocks.EMBEDDED_STONE).build());

    public static final EntityType<EntityMurasameSoul> MURASAME_SOUL = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            Murasame.prefix("murasame_soul"),
            EntityType.Builder.of(EntityMurasameSoul::new, MobCategory.MISC)
                    .sized(0.5f, 1.8f)
                    .clientTrackingRange(16)
                    .updateInterval(2)
                    .fireImmune()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Murasame.prefix("murasame_soul"))));

    static {
        FabricDefaultAttributeRegistry.register(MURASAME_SOUL, EntityMurasameSoul.createAttributes());
    }

    public static void init() {
    }
}
