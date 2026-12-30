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
public class Chumak extends WanderingTrader implements net.minecraft.world.entity.monster.RangedAttackMob {
    static final DeferredHolder<EntityType<?>, EntityType<Chumak>> TYPE = Ordynets.TYPES.register("chumak",
            () -> EntityType.Builder.<Chumak>of(Chumak::new, MobCategory.CREATURE).sized(0.6F, 1.95F).build("chumak"));

    public Chumak(EntityType<? extends Chumak> type, Level level) { super(type, level); }

    private int nextWalkHome;

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> SITTING =
            net.minecraft.network.syncher.SynchedEntityData.defineId(Chumak.class,
                    net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SITTING, false);
    }

    boolean isSitting() { return entityData.get(SITTING); }

    void setSitting(boolean sitting) { entityData.set(SITTING, sitting); }

    Player leader() {
        var data = getPersistentData();
        return data.hasUUID("kozaky_leader") ? level().getPlayerByUUID(data.getUUID("kozaky_leader")) : null;
    }

    private boolean armed() { return !getMainHandItem().isEmpty(); }

    private boolean gunner() { return getMainHandItem().is(Kozaky.MUSHKET.get()) || getMainHandItem().is(Kozaky.PISTOL.get()); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(1, new Dveri(this));
        goalSelector.addGoal(2, new Hopak(this));
        goalSelector.addGoal(4, new Vatra(this));
        if (getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation ground) ground.setCanOpenDoors(true);
        // the unarmed and the badly wounded run from raiders
        goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Ordynets.class, 14.0F, 0.7, 0.85) {
            @Override
            public boolean canUse() { return !getTags().contains("kozaky_rival") && (!armed() || getHealth() < 9) && super.canUse(); }
        });
        goalSelector.addGoal(3, new RangedAttackGoal(this, 0.6, 60, 20.0F) {
            @Override
            public boolean canUse() { return gunner() && super.canUse(); }
        });
        goalSelector.addGoal(4, new MeleeAttackGoal(this, 0.75, true) {
            @Override
            public boolean canUse() { return (armed() || getTags().contains("kozaky_rival")) && !gunner() && super.canUse(); }
        });
        goalSelector.addGoal(5, new Goal() {
            { setFlags(java.util.EnumSet.of(Goal.Flag.MOVE)); }

            private BlockPos home() {
                var data = getPersistentData();
                String key = data.contains("kozaky_home") ? "kozaky_home" : "kozaky_camp";
                return data.contains(key) ? BlockPos.of(data.getLong(key)) : null;
            }

            @Override
            public boolean canUse() {
                BlockPos home = home();
                double radius = level().isNight() ? 2.5 : 9;
                return tickCount >= nextWalkHome && leader() == null && getTarget() == null && home != null
                        && !home.closerToCenterThan(position(), radius);
            }

            @Override
            public void start() {
                nextWalkHome = tickCount + 200;
                BlockPos home = home();
                getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.55);
            }

            @Override
            public boolean canContinueToUse() { return getTarget() == null && !getNavigation().isDone(); }
        });
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.45, 0.001F) {
            @Override
            public boolean canUse() {
                return leader() == null && !(level().isNight() && getPersistentData().contains("kozaky_home")) && super.canUse();
            }
        });
        // cossacks called with the bunchuk walk with their commander
        goalSelector.addGoal(5, new Goal() {
            { setFlags(java.util.EnumSet.of(Goal.Flag.MOVE)); }

            @Override
            public boolean canUse() {
                Player leader = leader();
                return getTarget() == null && leader != null && distanceToSqr(leader) > 25;
            }

            @Override
            public void tick() {
                Player leader = leader();
                if (leader == null || tickCount % 10 != 0) return;
                if (distanceToSqr(leader) > 900) moveTo(leader.getX(), leader.getY(), leader.getZ());
                else getNavigation().moveTo(leader, 0.8);
            }
        });
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this));
        targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, Ordynets.class, false));
        targetSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this,
                net.minecraft.world.entity.monster.Monster.class, 10, true, false,
                e -> !(e instanceof net.minecraft.world.entity.monster.Creeper)
                        && !(e instanceof net.minecraft.world.entity.monster.EnderMan)));
        targetSelector.addGoal(4, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, Player.class,
                10, true, false, Stosunky::enemy));
    }

    @Override
    public void performRangedAttack(net.minecraft.world.entity.LivingEntity target, float power) {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel server)) return;
        swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        var muzzle = getEyePosition().add(getLookAngle());
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE, muzzle.x, muzzle.y - 0.2, muzzle.z, 20, 0.1, 0.1, 0.1, 0.02);
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.0F, 1.8F);
        if (random.nextInt(4) != 0) target.hurt(damageSources().mobAttack(this), 9.0F);
    }

    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        if (getTags().contains("kozaky_captive") && isAlive()) {
            if (!level().isClientSide && hand == net.minecraft.world.InteractionHand.MAIN_HAND) {
                if (!level().getEntitiesOfClass(Ordynets.class, getBoundingBox().inflate(20)).isEmpty()) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.translatable("kozaky.captive.guards"), true);
                } else {
                    removeTag("kozaky_captive");
                    setCustomName(net.minecraft.network.chat.Component.translatable("kozaky.freed"));
                    ItemStack reward = new ItemStack(Kozaky.DUKAT.get(), 8);
                    if (!player.getInventory().add(reward)) player.drop(reward, false);
                    player.displayClientMessage(net.minecraft.network.chat.Component.translatable("kozaky.captive.thanks"), false);
                }
            }
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (Stosunky.enemy(player) && isAlive()) {
            if (!level().isClientSide) player.displayClientMessage(net.minecraft.network.chat.Component.translatable("kozaky.noenemy"), true);
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isShiftKeyDown() && getTags().contains("kozaky_shynkar") && isAlive()) {
            if (!level().isClientSide && hand == net.minecraft.world.InteractionHand.MAIN_HAND) Zhyttia.rumour(player);
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player.isShiftKeyDown() && isAlive()) {
            if (!level().isClientSide && hand == net.minecraft.world.InteractionHand.MAIN_HAND) Quests.talk(player);
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide) {
            float discount = Stosunky.discount(player);
            for (MerchantOffer offer : getOffers()) {
                var cost = offer.getBaseCostA();
                offer.setSpecialPriceDiff(cost.is(Kozaky.DUKAT.get()) ? -Math.round(cost.getCount() * discount) : 0);
            }
        }
        return super.mobInteract(player, hand);
    }

    private record Good(int price, java.util.function.Supplier<ItemStack> stack) {}

    private static java.util.List<Good> goods() {
        return java.util.List.of(
            new Good(3, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "horilka")), 2)),
            new Good(4, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "medovukha")), 2)),
            new Good(2, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "pyvo")), 2)),
            new Good(4, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "nalyvka")), 2)),
            new Good(14, () -> new ItemStack(Kozaky.LUK.get(), 1)),
            new Good(3, () -> new ItemStack(Kozaky.SULYTSIA.get(), 4)),
            new Good(16, () -> new ItemStack(Kozaky.KALKAN.get(), 1)),
            new Good(20, () -> new ItemStack(Kozaky.POPONA.get(), 1)),
            new Good(6, () -> new ItemStack(Kozaky.ZIRKA.get(), 1)),
            new Good(2, () -> new ItemStack(Kozaky.TIUTIUN.get(), 4)),
            new Good(1, () -> new ItemStack(Kozaky.SUKHARI.get(), 6)),
            new Good(4, () -> new ItemStack(Kozaky.ZILLIA.get(), 1)),
            new Good(24, () -> new ItemStack(Kozaky.YATAGAN.get(), 1)),
            new Good(28, () -> new ItemStack(Kozaky.CHEKAN.get(), 1)),
            new Good(10, () -> new ItemStack(Kozaky.KAZNA.get(), 1)),
            new Good(10, () -> new ItemStack(Kozaky.TALER.get(), 1)),
            new Good(2, () -> new ItemStack(Kozaky.SIL.get(), 4)),
            new Good(2, () -> new ItemStack(Kozaky.TARANYA.get(), 3)),
            new Good(2, () -> new ItemStack(Kozaky.SALO.get(), 3)),
            new Good(3, () -> new ItemStack(Kozaky.KVAS.get())),
            new Good(3, () -> new ItemStack(Kozaky.VARENYKY.get())),
            new Good(2, () -> new ItemStack(Kozaky.KULI.get(), 8)),
            new Good(4, () -> new ItemStack(Kozaky.LIULKA.get())),
            new Good(5, () -> new ItemStack(Kozaky.PIDKOVA.get())),
            new Good(5, () -> new ItemStack(Kozaky.SULIIA.get())),
            new Good(6, () -> new ItemStack(Kozaky.SEREZHKA.get())),
            new Good(8, () -> new ItemStack(Kozaky.NAMYSTO.get())),
            new Good(8, () -> new ItemStack(Kozaky.POIAS.get())),
            new Good(8, () -> new ItemStack(Kozaky.TORBA.get())),
            new Good(8, () -> new ItemStack(Kozaky.ARKAN.get())),
            new Good(10, () -> new ItemStack(Kozaky.SHAPKA.get())),
            new Good(16, () -> new ItemStack(Kozaky.ZHUPAN.get())),
            new Good(20, () -> new ItemStack(Kozaky.BANDURA.get())),
            new Good(20, () -> new ItemStack(Kozaky.HRAMOTA.get())),
            new Good(30, () -> new ItemStack(Kozaky.PISTOL.get())),
            new Good(8, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "vyshyvanka")))),
            new Good(24, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "kontush")))),
            new Good(18, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "kozhukh")))),
            new Good(8, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "sharovary_syni")))),
            new Good(8, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "sharovary_chorni")))),
            new Good(7, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "choboty_chervoni")))),
            new Good(3, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "bryl")))),
            new Good(3, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "vinok")))),
            new Good(3, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "pampushky")))),
            new Good(10, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "svytka")))),
            new Good(18, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "zhupan_zelenyi")))),
            new Good(10, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "korsetka")))),
            new Good(8, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "plakhta")))),
            new Good(8, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "sharovary_zeleni")))),
            new Good(2, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "postoly")))),
            new Good(7, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "shapka_sira")))),
            new Good(7, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "shapka_bila")))),
            new Good(6, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "nahaika")))),
            new Good(14, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "kosa")))),
            new Good(20, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "kelep")))),
            new Good(40, () -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "plan")))));
    }

    private void charm(int price, String name) {
        Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, name));
        getOffers().add(new MerchantOffer(new ItemCost(Kozaky.DUKAT.get(), price), new ItemStack(item), 16, 1, 0.0F));
    }

    @Override
    protected void updateTrades() {
        if (getTags().contains("kozaky_vidun")) {
            charm(25, "obereh_kuli");
            charm(20, "obereh_bii");
            charm(15, "obereh_kin");
            return;
        }
        if (getTags().contains("kozaky_shynkar")) {
            for (String drink : new String[] {"horilka", "medovukha", "pyvo", "nalyvka", "kvas", "kosti"}) charm(2, drink);
            return;
        }
        // villagers live at home and sell only what a farm makes
        boolean villager = getPersistentData().contains("kozaky_home");
        var pool = new java.util.ArrayList<Good>(villager ? java.util.List.of(
                new Good(2, () -> new ItemStack(Kozaky.SALO.get(), 2)), new Good(2, () -> new ItemStack(Kozaky.KVAS.get())),
                new Good(3, () -> new ItemStack(Kozaky.VARENYKY.get())), new Good(2, () -> new ItemStack(Kozaky.PAMPUSHKY.get(), 2)),
                new Good(1, () -> new ItemStack(Items.BREAD, 3)), new Good(1, () -> new ItemStack(Items.EGG, 6)),
                new Good(3, () -> new ItemStack(Items.HONEY_BOTTLE, 2)), new Good(6, () -> new ItemStack(Items.LEAD))) : goods());
        int offers = villager ? 1 + random.nextInt(3) : 4 + random.nextInt(4);
        for (int i = 0; i < offers && !pool.isEmpty(); i++) {
            Good good = pool.remove(random.nextInt(pool.size()));
            int price = Math.max(1, Math.round(good.price() * (0.7F + random.nextFloat() * 0.7F)));
            getOffers().add(new MerchantOffer(new ItemCost(Kozaky.DUKAT.get(), price), good.stack().get(),
                    1 + random.nextInt(villager ? 3 : 5), 1, 0.0F));
        }
        var wanted = new java.util.ArrayList<ItemCost>(java.util.List.of(new ItemCost(Items.WHEAT, 16), new ItemCost(Items.LEATHER, 6),
                new ItemCost(Items.IRON_INGOT, 4), new ItemCost(Items.BREAD, 6), new ItemCost(Items.PORKCHOP, 8),
                new ItemCost(Items.WHITE_WOOL, 10), new ItemCost(Items.COAL, 12)));
        for (int i = 1 + random.nextInt(2); i > 0; i--) {
            getOffers().add(new MerchantOffer(wanted.remove(random.nextInt(wanted.size())),
                    new ItemStack(Kozaky.DUKAT.get()), 2 + random.nextInt(4), 1, 0.0F));
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        updateSwingTime();
        if (level().isClientSide) return;
        var data = getPersistentData();
        int age = data.getInt("kozaky_age") + 1;
        data.putInt("kozaky_age", age);
        if (tickCount % 80 == 0 && getTarget() == null) heal(1.0F);
        if (data.contains("kozaky_camp")) {
            BlockPos camp = BlockPos.of(data.getLong("kozaky_camp"));
            // the leader unpacks on arrival, or after half a minute
            if (data.getBoolean("kozaky_leader") && !data.getBoolean("kozaky_unpacked")
                    && (age > 600 || camp.closerToCenterThan(position(), 6))) {
                unpack(data, camp);
            }
        }
        if (data.contains("kozaky_camp") && age > 20000 && !isTrading()) discard();
    }

    private void unpack(net.minecraft.nbt.CompoundTag data, BlockPos camp) {
        data.putBoolean("kozaky_unpacked", true);
        BlockPos at = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, camp);
        VizCart cart = VizCart.TYPE.get().create(level());
        if (cart != null) {
            cart.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextInt(360), 0);
            level().addFreshEntity(cart);
            data.putUUID("kozaky_cartid", cart.getUUID());
        }
        BlockPos fire = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, camp.offset(0, 0, 4));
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
