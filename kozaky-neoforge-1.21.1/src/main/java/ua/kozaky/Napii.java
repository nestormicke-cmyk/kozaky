package ua.kozaky;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;

/** A drink: a short bonus, and a heavy head after too many. It can stand on a table. */
public class Napii extends ItemNameBlockItem {
    private final Holder<MobEffect> bonus;

    private Napii(Block block, Properties props, Holder<MobEffect> bonus) {
        super(block, props);
        this.bonus = bonus;
    }

    static class Bottle extends Block {
        Bottle(Properties props) { super(props); }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Block.box(5, 0, 5, 11, 12, 11);
        }
    }

    static void register(String name, Holder<MobEffect> bonus) {
        var block = Food.BLOCKS.register(name, () -> new Bottle(BlockBehaviour.Properties.of().instabreak()
                .sound(SoundType.GLASS).noOcclusion()));
        Kozaky.ITEMS.register(name, () -> new Napii(block.get(), new Properties().stacksTo(16)
                .food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).alwaysEdible()
                        .usingConvertsTo(Items.GLASS_BOTTLE).build()), bonus));
    }

    static void load() {
        register("horilka", MobEffects.DAMAGE_RESISTANCE);
        register("medovukha", MobEffects.REGENERATION);
        register("pyvo", MobEffects.DIG_SPEED);
        register("nalyvka", MobEffects.ABSORPTION);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide && entity instanceof Player player) {
            var data = player.getPersistentData();
            long now = level.getGameTime();
            // one cup wears off each minute
            int cups = (int) Math.max(0, data.getInt("kozaky_cups") - (now - data.getLong("kozaky_drank")) / 1200) + 1;
            data.putInt("kozaky_cups", cups);
            data.putLong("kozaky_drank", now);
            player.addEffect(new MobEffectInstance(bonus, 1200, 0));
            if (cups >= 3) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 300, 0));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 300, 0));
                player.displayClientMessage(Component.translatable("kozaky.drunk"), true);
            }
            if (cups >= 5) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600, 0));
            }
        }
        return result;
    }
}
