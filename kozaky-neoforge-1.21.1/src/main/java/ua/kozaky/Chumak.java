package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.registries.DeferredHolder;

/** A travelling salt trader. The first one of a party looks after the cart. */
public class Chumak extends WanderingTrader {
    static final DeferredHolder<EntityType<?>, EntityType<Chumak>> TYPE = Ordynets.TYPES.register("chumak",
            () -> EntityType.Builder.<Chumak>of(Chumak::new, MobCategory.CREATURE).sized(0.6F, 1.95F).build("chumak"));

    public Chumak(EntityType<? extends Chumak> type, Level level) { super(type, level); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(2, new PanicGoal(this, 0.7));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.55));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.4));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void updateTrades() {
        sell(2, new ItemStack(Kozaky.SIL.get(), 4));
        sell(2, new ItemStack(Kozaky.TARANYA.get(), 3));
        sell(2, new ItemStack(Kozaky.SALO.get(), 3));
        sell(3, new ItemStack(Kozaky.KVAS.get()));
        sell(2, new ItemStack(Kozaky.KULI.get(), 8));
        sell(4, new ItemStack(Kozaky.LIULKA.get()));
        sell(10, new ItemStack(Kozaky.SHAPKA.get()));
        sell(20, new ItemStack(Kozaky.HRAMOTA.get()));
        buy(Items.WHEAT, 16);
        buy(Items.LEATHER, 6);
        buy(Items.IRON_INGOT, 4);
    }

    private void sell(int price, ItemStack goods) {
        getOffers().add(new MerchantOffer(new ItemCost(Kozaky.DUKAT.get(), price), goods, 16, 1, 0.0F));
    }

    private void buy(Item item, int count) {
        getOffers().add(new MerchantOffer(new ItemCost(item, count), new ItemStack(Kozaky.DUKAT.get()), 16, 1, 0.0F));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        var data = getPersistentData();
        int age = data.getInt("kozaky_age") + 1;
        data.putInt("kozaky_age", age);
        if (data.contains("kozaky_camp")) {
            BlockPos camp = BlockPos.of(data.getLong("kozaky_camp"));
            if (!hasRestriction()) restrictTo(camp, 7);
            // the leader unpacks on arrival, or after half a minute
            if (data.getBoolean("kozaky_leader") && !data.getBoolean("kozaky_unpacked")
                    && (age > 600 || camp.closerToCenterThan(position(), 6))) {
                unpack(data, camp);
            }
        }
        if (age > 20000 && !isTrading()) discard();
    }

    private void unpack(net.minecraft.nbt.CompoundTag data, BlockPos camp) {
        data.putBoolean("kozaky_unpacked", true);
        BlockPos cart = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, camp);
        BlockPos fire = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, camp.offset(0, 0, 3));
        if (level().getBlockState(cart).canBeReplaced()) {
            level().setBlockAndUpdate(cart, BuiltIn.viz().defaultBlockState());
            data.putLong("kozaky_cart", cart.asLong());
        }
        if (level().getBlockState(fire).canBeReplaced() && level().getBlockState(fire.below()).isSolid()) {
            level().setBlockAndUpdate(fire, Blocks.CAMPFIRE.defaultBlockState());
            data.putLong("kozaky_fire", fire.asLong());
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!level().isClientSide && reason.shouldDestroy()) {
            var data = getPersistentData();
            pack(data, "kozaky_cart", BuiltIn.viz());
            pack(data, "kozaky_fire", Blocks.CAMPFIRE);
        }
        super.remove(reason);
    }

    private void pack(net.minecraft.nbt.CompoundTag data, String key, net.minecraft.world.level.block.Block block) {
        if (!data.contains(key)) return;
        BlockPos pos = BlockPos.of(data.getLong(key));
        if (level().getBlockState(pos).is(block)) level().removeBlock(pos, false);
        data.remove(key);
    }

    @Override
    protected SoundEvent getAmbientSound() { return null; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PLAYER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PLAYER_DEATH; }

    private static class BuiltIn {
        static net.minecraft.world.level.block.Block viz() {
            return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "viz"));
        }
    }
}
