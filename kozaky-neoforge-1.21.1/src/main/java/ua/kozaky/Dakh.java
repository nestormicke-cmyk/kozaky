package ua.kozaky;

import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Thatch, reed and wooden shingle for roofs. */
public class Dakh {
    record Roof(DeferredBlock<Block> block, DeferredBlock<StairBlock> stairs, DeferredBlock<SlabBlock> slab) {}

    static final Roof STRIKHA = roof("strikha"), OCHERET = roof("ocheret"), GONT = roof("gont");
    static final DeferredBlock<Block> CROSS = Food.BLOCKS.register("khrest_bani", () -> new Block(props().noOcclusion()));

    static {
        Kozaky.ITEMS.registerSimpleBlockItem("khrest_bani", CROSS);
    }

    static void load() {}

    private static BlockBehaviour.Properties props() {
        return BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.GRASS);
    }

    private static Roof roof(String name) {
        DeferredBlock<Block> block = Food.BLOCKS.register(name, () -> new Block(props()));
        DeferredBlock<StairBlock> stairs = Food.BLOCKS.register(name + "_stairs",
                () -> new StairBlock(Blocks.HAY_BLOCK.defaultBlockState(), props()));
        DeferredBlock<SlabBlock> slab = Food.BLOCKS.register(name + "_slab", () -> new SlabBlock(props()));
        Kozaky.ITEMS.registerSimpleBlockItem(name, block);
        Kozaky.ITEMS.registerSimpleBlockItem(name + "_stairs", stairs);
        Kozaky.ITEMS.registerSimpleBlockItem(name + "_slab", slab);
        return new Roof(block, stairs, slab);
    }
}
