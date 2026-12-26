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
        goalSelector.addGoal(2, new OpenDoorGoal(this, true));
        if (getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation ground) ground.setCanOpenDoors(true);
        goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 0.7, true));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.55));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.4));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(this, Ordynets.class, true));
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
        if (player.isShiftKeyDown() && isAlive()) {
            if (!level().isClientSide && hand == net.minecraft.world.InteractionHand.MAIN_HAND) Quests.talk(player);
            return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    private record Good(int price, java.util.function.Supplier<ItemStack> stack) {}

    private static java.util.List<Good> goods() {
        return java.util.List.of(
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

    @Override
    protected void updateTrades() {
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
        if (data.contains("kozaky_camp")) {
            BlockPos camp = BlockPos.of(data.getLong("kozaky_camp"));
            if (!hasRestriction()) restrictTo(camp, 7);
            // the leader unpacks on arrival, or after half a minute
            if (data.getBoolean("kozaky_leader") && !data.getBoolean("kozaky_unpacked")
                    && (age > 600 || camp.closerToCenterThan(position(), 6))) {
                unpack(data, camp);
            }
        }
        if (data.contains("kozaky_camp") && age > 20000 && !isTrading()) discard();
        // villagers go home for the night
        if (data.contains("kozaky_home") && age % 100 == 1) {
            restrictTo(BlockPos.of(data.getLong("kozaky_home")), level().isNight() ? 2 : 9);
        }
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
