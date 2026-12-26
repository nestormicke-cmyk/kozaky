package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A white clay house with a straw roof, a yard and furniture. */
public class Mazanka extends Feature<NoneFeatureConfiguration> {
    static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Kozaky.ID);
    static {
        FEATURES.register("mazanka", Mazanka::new);
    }

    public Mazanka() { super(NoneFeatureConfiguration.CODEC); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return build(context.level(), context.origin().below().offset(-5, 0, -3));
    }

    static boolean vegetation(BlockState state) {
        return state.getFluidState().isEmpty() && (state.canBeReplaced() || state.is(net.minecraft.tags.BlockTags.FLOWERS)
                || state.getBlock() instanceof BushBlock && !(state.getBlock() instanceof CropBlock));
    }

    static <T> T pick(net.minecraft.util.RandomSource random, java.util.List<T> list) {
        return list.get(random.nextInt(list.size()));
    }

    // origin is kept as the north-west corner for the old callers; the side is random
    static boolean build(WorldGenLevel level, BlockPos origin) {
        return Khata.house(level, origin.offset(5, 0, 3), pick(level.getRandom(), java.util.List.of(Rotation.values())));
    }

    /** A drawing that turns into a house where it is used. */
    public static class Plan extends Item {
        public Plan(Properties props) { super(props); }

        @Override
        public InteractionResult useOn(UseOnContext context) {
            if (context.getLevel() instanceof net.minecraft.server.level.ServerLevel level) {
                BlockPos ground = context.getClickedPos();
                while (vegetation(level.getBlockState(ground)) && ground.getY() > context.getClickedPos().getY() - 4) ground = ground.below();
                // the door looks at whoever places the house
                Direction look = context.getHorizontalDirection();
                if (Khata.house(level, ground.relative(look, 9), Khata.facing(look.getOpposite()))) {
                    if (context.getPlayer() != null && !context.getPlayer().getAbilities().instabuild) context.getItemInHand().shrink(1);
                } else if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("kozaky.mazanka.nospace"), true);
                }
            }
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
    }
}
