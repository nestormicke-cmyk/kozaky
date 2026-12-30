package ua.kozaky;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** Life of the steppe: charms, wild herds, the old charm-maker and the chronicle. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Zhyttia {
    private static boolean wears(Player player, Item item) {
        return CuriosApi.getCuriosInventory(player).map(curios -> curios.isEquipped(item)).orElse(false);
    }

    @SubscribeEvent
    static void shield(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player && event.getSource().is(DamageTypeTags.IS_PROJECTILE)
                && wears(player, Kozaky.OBEREH_KULI.get())) {
            event.setAmount(event.getAmount() * 0.5F);
        }
    }

    private static BlockPos around(ServerPlayer player, int distance) {
        var level = player.serverLevel();
        double angle = level.random.nextDouble() * Math.PI * 2;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(player.getBlockX() + (int) (Math.cos(angle) * distance),
                player.getBlockY() + 16, player.getBlockZ() + (int) (Math.sin(angle) * distance));
        if (!level.isLoaded(pos)) return null;
        for (int i = 0; i < 40; i++, pos.move(0, -1, 0)) {
            var state = level.getBlockState(pos);
            if (!state.isAir() && !Mazanka.vegetation(state)) return state.getFluidState().isEmpty() ? pos.above() : null;
        }
        return null;
    }

    static void vidun(ServerLevel level, BlockPos at) {
        Chumak old = Chumak.TYPE.get().create(level);
        if (old == null) return;
        old.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        old.addTag("kozaky_vidun");
        old.getPersistentData().putLong("kozaky_home", at.asLong());
        old.setCustomName(Component.translatable("kozaky.vidun"));
        old.setCustomNameVisible(true);
        level.addFreshEntity(old);
    }

    static void rumour(Player player) {
        if (!(player instanceof ServerPlayer server)) return;
        BlockPos at = around(server, 50 + server.getRandom().nextInt(40));
        if (at == null || server.getInventory().countItem(Kozaky.DUKAT.get()) < 5
                || !server.serverLevel().getBlockState(at.below()).is(net.minecraft.tags.BlockTags.DIRT)) {
            player.displayClientMessage(Component.translatable("kozaky.rumour.no"), false);
            return;
        }
        server.getInventory().clearOrCountMatchingItems(s -> s.is(Kozaky.DUKAT.get()), 5, server.inventoryMenu.getCraftSlots());
        server.serverLevel().setBlockAndUpdate(at, net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "kurhan")).defaultBlockState());
        player.displayClientMessage(Component.translatable("kozaky.rumour", at.getX(), at.getY(), at.getZ()), false);
    }

    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 40 != 0) return;
        if (player.getHealth() < 8 && wears(player, Kozaky.OBEREH_BII.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 1, true, false));
        }
        if (player.getVehicle() instanceof LivingEntity horse && wears(player, Kozaky.OBEREH_KIN.get())) {
            horse.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, true, false));
        }
        if (player.tickCount % 4800 != 0 || player.isSpectator()) return;
        ServerLevel level = player.serverLevel();
        BlockPos at = around(player, 45);
        if (at == null || !level.canSeeSky(player.blockPosition())) return;
        int roll = level.random.nextInt(12);
        if (roll < 3) {
            for (int i = 0; i < 4 + level.random.nextInt(3); i++) {
                Mob horse = EntityType.HORSE.create(level);
                if (horse == null) continue;
                horse.moveTo(at.getX() + i % 3, at.getY(), at.getZ() + i / 3, 0, 0);
                horse.finalizeSpawn(level, level.getCurrentDifficultyAt(at), net.minecraft.world.entity.MobSpawnType.EVENT, null);
                level.addFreshEntity(horse);
            }
        } else if (roll == 3 && level.getEntitiesOfClass(Chumak.class, player.getBoundingBox().inflate(100),
                c -> c.getTags().contains("kozaky_vidun")).isEmpty()) {
            vidun(level, at);
            player.displayClientMessage(Component.translatable("kozaky.vidun.near"), false);
        }
    }

    static void chronicle(Player player) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        List<Filterable<Component>> pages = new java.util.ArrayList<>();
        for (int i = 0; i < 6; i++) pages.add(Filterable.passThrough(Component.translatable("kozaky.book." + i)));
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("Літопис"), "Козак", 0, pages, true));
        if (!player.getInventory().add(book)) player.drop(book, false);
    }

    @SubscribeEvent
    static void join(PlayerEvent.PlayerLoggedInEvent event) {
        var data = Stosunky.data(event.getEntity());
        if (!data.getBoolean("kozaky_book")) {
            data.putBoolean("kozaky_book", true);
            chronicle(event.getEntity());
        }
    }
}
