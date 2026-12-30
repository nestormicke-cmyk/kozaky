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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Four drinks, each with its own gifts and its own hangover. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Napii extends ItemNameBlockItem {
    private final String kind;

    private Napii(Block block, Properties props, String kind) {
        super(block, props);
        this.kind = kind;
    }

    static class Bottle extends Block {
        Bottle(Properties props) { super(props); }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Block.box(5, 0, 5, 11, 12, 11);
        }
    }

    private static void register(String name) {
        var block = Food.BLOCKS.register(name, () -> new Bottle(BlockBehaviour.Properties.of().instabreak()
                .sound(SoundType.GLASS).noOcclusion()));
        Kozaky.ITEMS.register(name, () -> new Napii(block.get(), new Properties().stacksTo(16)
                .food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).alwaysEdible()
                        .usingConvertsTo(Items.GLASS_BOTTLE).build()), name));
    }

    static void load() {
        register("horilka");
        register("medovukha");
        register("pyvo");
        register("nalyvka");
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.DRINK; }

    private static void give(Player player, Holder<MobEffect> effect, int seconds, int level) {
        player.addEffect(new MobEffectInstance(effect, seconds * 20, level));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (level.isClientSide || !(entity instanceof Player player)) return result;
        var data = player.getPersistentData();
        long now = level.getGameTime();
        // one cup wears off each minute
        int cups = (int) Math.max(0, data.getInt("kozaky_cups") - (now - data.getLong("kozaky_drank")) / 1200) + 1;
        data.putInt("kozaky_cups", cups);
        data.putLong("kozaky_drank", now);
        boolean drunk = cups >= 3;
        switch (kind) {
            case "horilka" -> {
                // courage: hits harder, feels less, sees worse
                give(player, MobEffects.DAMAGE_BOOST, 60, 1);
                give(player, MobEffects.DAMAGE_RESISTANCE, 60, 0);
                player.setTicksFrozen(0);
                give(player, MobEffects.CONFUSION, drunk ? 25 : 8, 0);
                if (drunk) give(player, MobEffects.BLINDNESS, 8, 0);
            }
            case "medovukha" -> {
                // warm honey: heals, brings luck, then makes sleepy
                give(player, MobEffects.REGENERATION, 30, 1);
                give(player, MobEffects.LUCK, 180, 0);
                if (drunk) {
                    give(player, MobEffects.MOVEMENT_SLOWDOWN, 45, 1);
                    give(player, MobEffects.DARKNESS, 10, 0);
                }
            }
            case "pyvo" -> {
                // a working drink: faster hands and a full belly
                give(player, MobEffects.DIG_SPEED, 120, 1);
                player.getFoodData().eat(5, 0.6F);
                if (drunk) {
                    give(player, MobEffects.HUNGER, 30, 1);
                    give(player, MobEffects.WEAKNESS, 45, 0);
                }
            }
            default -> {
                // cherry liqueur: light feet and dancing
                give(player, MobEffects.MOVEMENT_SPEED, 60, 1);
                give(player, MobEffects.JUMP, 60, 1);
                give(player, MobEffects.ABSORPTION, 90, 1);
                if (drunk) {
                    give(player, MobEffects.SLOW_FALLING, 20, 0);
                    give(player, MobEffects.CONFUSION, 15, 0);
                }
            }
        }
        if (drunk) {
            data.putLong("kozaky_stagger", now + 600);
            player.displayClientMessage(Component.translatable("kozaky.drunk." + kind), true);
        }
        return result;
    }

    // a drunk cossack does not walk straight
    @SubscribeEvent
    static void stagger(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % 30 != 0 || !player.onGround() || player.isPassenger()) return;
        if (player.getPersistentData().getLong("kozaky_stagger") <= player.level().getGameTime()) return;
        var random = player.getRandom();
        player.push((random.nextDouble() - 0.5) * 0.5, 0, (random.nextDouble() - 0.5) * 0.5);
        player.hurtMarked = true;
    }
}
