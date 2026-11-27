package cn.adwadg.murasame.Blocks;

import cn.adwadg.murasame.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ProtectedStoneBlock extends Block {

    public ProtectedStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return ModConfig.STONE_UNBREAKABLE.get() ? 0.0F : super.getDestroyProgress(state, player, level, pos);
    }
}
