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
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.7, true));
        goalSelector.addGoal(3, new CampGoal());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.4));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this, Chumak.class).setAlertOthers());
        targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, Ordynets.class, false));
    }

    // walks back to the camp when there is nobody to fight; unlike restrictTo it does not limit targets
    private class CampGoal extends Goal {
        CampGoal() { setFlags(java.util.EnumSet.of(Flag.MOVE)); }

        private BlockPos camp() { return BlockPos.of(getPersistentData().getLong("kozaky_camp")); }

        @Override
        public boolean canUse() {
            return getPersistentData().contains("kozaky_camp") && getTarget() == null
                    && !camp().closerToCenterThan(position(), 9);
        }

        @Override
        public boolean canContinueToUse() { return getTarget() == null && !getNavigation().isDone(); }

        @Override
        public void start() {
            BlockPos camp = camp();
            getNavigation().moveTo(camp.getX() + 0.5, getY(), camp.getZ() + 0.5, 0.55);
        }
    }

    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        if (player.isShiftKeyDown() && isAlive()) {
            if (!level().isClientSide && hand == net.minecraft.world.InteractionHand.MAIN_HAND) Quests.talk(player);
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide) player.displayClientMessage(
                net.minecraft.network.chat.Component.translatable("kozaky.chumak.hint"), true);
        return super.mobInteract(player, hand);
    }

    @Override
    protected void updateTrades() {
        sell(2, new ItemStack(Kozaky.SIL.get(), 4));
        sell(2, new ItemStack(Kozaky.TARANYA.get(), 3));
        sell(3, new ItemStack(Kozaky.KVAS.get()));
        sell(2, new ItemStack(Kozaky.KULI.get(), 8));
        record Goods(int price, Item item, int count) {}
        var pool = new java.util.ArrayList<Goods>(java.util.List.of(
                new Goods(2, Kozaky.SALO.get(), 3),
                new Goods(3, Kozaky.KOVBASA.get(), 2),
                new Goods(2, Kozaky.PYRIZHOK.get(), 4),
                new Goods(4, Kozaky.MEDOVUKHA.get(), 1),
                new Goods(3, Kozaky.VARENYKY.get(), 1),
                new Goods(4, Kozaky.BORSHCH.get(), 1),
                new Goods(3, Kozaky.HALUSHKY.get(), 1),
                new Goods(3, Kozaky.KULISH.get(), 1),
                new Goods(2, Kozaky.UZVAR.get(), 1),
                new Goods(2, Kozaky.RYAZHANKA.get(), 1),
                new Goods(4, Kozaky.LIULKA.get(), 1),
                new Goods(5, Kozaky.KYSET.get(), 1),
                new Goods(3, Kozaky.LOZHKA.get(), 1),
                new Goods(5, Kozaky.KHUSTKA.get(), 1),
                new Goods(5, Kozaky.PIDKOVA.get(), 1),
                new Goods(5, Kozaky.SULIIA.get(), 1),
                new Goods(6, Kozaky.SEREZHKA.get(), 1),
                new Goods(6, Kozaky.KHREST.get(), 1),
                new Goods(7, Kozaky.OBEREH.get(), 1),
                new Goods(7, Kozaky.VOVCHYI_ZUB.get(), 1),
                new Goods(8, Kozaky.NAMYSTO.get(), 1),
                new Goods(8, Kozaky.POIAS.get(), 1),
                new Goods(8, Kozaky.TORBA.get(), 1),
                new Goods(12, Kozaky.PERSTEN.get(), 1),
                new Goods(9, Kozaky.POROKHIVNYTSIA.get(), 1),
                new Goods(7, Kozaky.NIZH.get(), 1),
                new Goods(8, Kozaky.NAHAIKA.get(), 1),
                new Goods(8, Kozaky.ARKAN.get(), 1),
                new Goods(14, Kozaky.KELEP.get(), 1),
                new Goods(14, Kozaky.SPYS.get(), 1),
                new Goods(16, Kozaky.SHABLIA.get(), 1),
                new Goods(18, Kozaky.PERNACH.get(), 1),
                new Goods(20, Kozaky.BULAVA.get(), 1),
                new Goods(10, Kozaky.SHAPKA.get(), 1),
                new Goods(16, Kozaky.ZHUPAN.get(), 1),
                new Goods(12, Kozaky.SHAROVARY.get(), 1),
                new Goods(8, Kozaky.CHOBOTY.get(), 1),
                new Goods(20, Kozaky.BANDURA.get(), 1),
                new Goods(20, Kozaky.HRAMOTA.get(), 1),
                new Goods(30, Kozaky.PISTOL.get(), 1),
                new Goods(48, Kozaky.MUSHKET.get(), 1),
                new Goods(2, Items.GUNPOWDER, 4),
                new Goods(2, Items.ARROW, 8),
                new Goods(4, Items.LEAD, 1),
                new Goods(18, Items.SADDLE, 1),
                new Goods(3, Items.LANTERN, 2),
                new Goods(3, Items.HONEY_BOTTLE, 1),
                new Goods(1, Items.APPLE, 4)));
        // the leader carries everything, the others each have their own selection
        int wanted = getPersistentData().getBoolean("kozaky_leader") ? pool.size() : 16;
        for (int i = 0; i < wanted && !pool.isEmpty(); i++) {
            Goods goods = pool.remove(random.nextInt(pool.size()));
            sell(goods.price(), new ItemStack(goods.item(), goods.count()));
        }
        buy(Items.WHEAT, 16);
        buy(Items.LEATHER, 6);
        buy(Items.IRON_INGOT, 4);
        buy(Items.BREAD, 6);
        buy(Items.PORKCHOP, 8);
        buy(Items.COAL, 12);
        buy(Items.STRING, 10);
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
        updateSwingTime();
        if (level().isClientSide) return;
        if (tickCount % 50 == 0 && Looks.smokes(this)) {
            var mouth = getEyePosition().add(getLookAngle().scale(0.6)).add(0, -0.1, 0);
            ((net.minecraft.server.level.ServerLevel) level()).sendParticles(
                    net.minecraft.core.particles.ParticleTypes.SMOKE, mouth.x, mouth.y, mouth.z, 3, 0.02, 0.05, 0.02, 0.005);
        }
        var data = getPersistentData();
        int age = data.getInt("kozaky_age") + 1;
        data.putInt("kozaky_age", age);
        if (data.contains("kozaky_camp")) {
            BlockPos camp = BlockPos.of(data.getLong("kozaky_camp"));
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
        BlockPos at = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, camp);
        VizCart cart = VizCart.TYPE.get().create(level());
        if (cart != null) {
            cart.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextBoolean() ? 0 : 180, 0);
            level().addFreshEntity(cart);
            data.putUUID("kozaky_cartid", cart.getUUID());
        }
        BlockPos fire = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, camp.offset(0, 0, 6));
        if (level().getBlockState(fire).canBeReplaced() && level().getBlockState(fire.below()).isSolid()) {
            level().setBlockAndUpdate(fire, Blocks.CAMPFIRE.defaultBlockState());
            data.putLong("kozaky_fire", fire.asLong());
        }
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (level() instanceof net.minecraft.server.level.ServerLevel server && reason.shouldDestroy()) {
            var data = getPersistentData();
            if (data.hasUUID("kozaky_cartid")) {
                Entity cart = server.getEntity(data.getUUID("kozaky_cartid"));
                if (cart != null) cart.discard();
            }
            if (data.contains("kozaky_fire")) {
                BlockPos fire = BlockPos.of(data.getLong("kozaky_fire"));
                if (level().getBlockState(fire).is(Blocks.CAMPFIRE)) level().removeBlock(fire, false);
            }
        }
        super.remove(reason);
    }

    @Override
    protected SoundEvent getAmbientSound() { return null; }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.PLAYER_HURT; }

    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.PLAYER_DEATH; }
}
