package cn.adwadg.murasame.Registry;

import cn.adwadg.murasame.Blocks.EmbeddedBladeStoneBlock;
import cn.adwadg.murasame.Murasame;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

public class ModBlocks {

    public static final Block EMBEDDED_STONE = new EmbeddedBladeStoneBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .setId(blockKey("embedded_stone"))
                    .noLootTable()
                    .explosionResistance(3600000.0F)
                    .pushReaction(PushReaction.BLOCK));
    public static final Block EMPTY_STONE = new Block(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                    .setId(blockKey("empty_stone")));

    public static final Item EMBEDDED_STONE_ITEM = new BlockItem(EMBEDDED_STONE,
            new Item.Properties().setId(itemKey("embedded_stone")));
    public static final Item EMPTY_STONE_ITEM = new BlockItem(EMPTY_STONE,
            new Item.Properties().setId(itemKey("empty_stone")));

    private static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, Murasame.prefix(name));
    }

    private static ResourceKey<Item> itemKey(String name) {
        return ResourceKey.create(Registries.ITEM, Murasame.prefix(name));
    }

    static {
        Registry.register(BuiltInRegistries.BLOCK, Murasame.prefix("embedded_stone"), EMBEDDED_STONE);
        Registry.register(BuiltInRegistries.BLOCK, Murasame.prefix("empty_stone"), EMPTY_STONE);

        Registry.register(BuiltInRegistries.ITEM, Murasame.prefix("embedded_stone"), EMBEDDED_STONE_ITEM);
        Registry.register(BuiltInRegistries.ITEM, Murasame.prefix("empty_stone"), EMPTY_STONE_ITEM);
    }

    public static void init() {
    }
}
