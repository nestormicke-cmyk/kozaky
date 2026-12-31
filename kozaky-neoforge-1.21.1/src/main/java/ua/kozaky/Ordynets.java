package ua.kozaky;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class Ordynets extends Monster implements RangedAttackMob {
    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Kozaky.ID);
    static final DeferredHolder<EntityType<?>, EntityType<Ordynets>> TYPE = TYPES.register("ordynets",
            () -> EntityType.Builder.of(Ordynets::new, MobCategory.MONSTER).sized(0.6F, 1.95F).build("ordynets"));

    public Ordynets(EntityType<? extends Ordynets> type, Level level) { super(type, level); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RangedBowAttackGoal<>(this, 1.0, 30, 16.0F));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.15, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, net.minecraft.world.entity.LivingEntity.class, 24.0F, 1.2, 1.4,
                e -> e instanceof Player || e instanceof Chumak) {
            @Override
            public boolean canUse() { return getTags().contains("kozaky_flee") && super.canUse(); }
        });
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                e -> !Stosunky.truce(e) && !getTags().contains("kozaky_flee")));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Chumak.class, 10, true, false,
                e -> !e.getTags().contains("kozaky_captive")));
    }

    // ten ducats buy a day of peace
    @Override
    protected net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(Kozaky.DUKAT.get()) || held.getCount() < 10) return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            if (!player.getAbilities().instabuild) held.shrink(10);
            Stosunky.data(player).putLong("kozaky_truce", level().getGameTime() + 24000);
            for (Ordynets other : level().getEntitiesOfClass(Ordynets.class, getBoundingBox().inflate(32))) {
                if (other.getTarget() == player) other.setTarget(null);
            }
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("kozaky.truce"), false);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        Arrow arrow = new Arrow(level(), this, new ItemStack(Items.ARROW), getMainHandItem());
        double x = target.getX() - getX();
        double z = target.getZ() - getZ();
        double y = target.getY(0.33) - arrow.getY() + Math.hypot(x, z) * 0.2;
        arrow.shoot(x, y, z, 1.6F, 8.0F);
        level().addFreshEntity(arrow);
    }

    @EventBusSubscriber(modid = Kozaky.ID, bus = EventBusSubscriber.Bus.MOD)
    public static class Setup {
        @SubscribeEvent
        static void attributes(EntityAttributeCreationEvent event) {
            event.put(Chumak.TYPE.get(), net.minecraft.world.entity.Mob.createMobAttributes()
                    .add(Attributes.MAX_HEALTH, 30).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.MOVEMENT_SPEED, 0.5)
                    .add(Attributes.FOLLOW_RANGE, 48).build());
            for (var type : java.util.List.of(Maister.KOVAL, Maister.ZNAKHARKA, Maister.SUDIA, Maister.KOBZAR, Maister.PIP,
                    Maister.VOROZHKA, Maister.PYSAR)) {
                event.put(type.get(), net.minecraft.world.entity.Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.45)
                        .add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.FOLLOW_RANGE, 24).build());
            }
            event.put(Moskovyt.TYPE.get(), Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 36).add(Attributes.MOVEMENT_SPEED, 0.25)
                    .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 40).build());
            event.put(TYPE.get(), Monster.createMonsterAttributes()
                    .add(Attributes.MAX_HEALTH, 30).add(Attributes.MOVEMENT_SPEED, 0.28)
                    .add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 40).build());
        }
    }
}
