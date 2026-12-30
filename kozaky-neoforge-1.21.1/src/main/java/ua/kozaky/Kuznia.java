package ua.kozaky;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Upgrading weapons: pay the smith, or rent the anvil and forge them yourself. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Kuznia {
    private static class Work {
        int hits, misses, start;
        ItemStack weapon;
    }

    private static final Map<UUID, Work> WORK = new HashMap<>();
    private static final int WIDTH = 21;

    static int level(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt("kozaky_forge");
    }

    private static boolean weapon(ItemStack stack) { return stack.getItem() instanceof SwordItem || stack.getItem() instanceof Gun; }

    static void menu(Player player) {
        Menu.title(player, "kozaky.smith.hello");
        ItemStack held = player.getMainHandItem();
        int next = level(held) + 1;
        if (weapon(held) && next <= 3) {
            Menu.button(player, Component.translatable("kozaky.smith.upgrade", held.getHoverName(), next * 15, next * 2), "smith up");
        }
        if (held.isDamaged()) Menu.button(player, Component.translatable("kozaky.smith.repair", 5), "smith fix");
        Menu.button(player, Component.translatable("kozaky.smith.rent", 5), "smith rent");
    }

    // level 4 and 5 can only be reached by forging yourself
    private static void improve(Player player, ItemStack stack, int level) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt("kozaky_forge", level));
        var id = ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "forge");
        var entries = new ArrayList<>(stack.getAttributeModifiers().modifiers());
        entries.removeIf(entry -> entry.modifier().id().equals(id));
        entries.add(new ItemAttributeModifiers.Entry(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(id, level, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND));
        stack.set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(entries, true));
        stack.setDamageValue(0);
        String stars = "★".repeat(level);
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(stack.getDescriptionId()).append(" " + stars));
        player.displayClientMessage(Component.translatable("kozaky.smith.done", stars), false);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    static void act(ServerPlayer player, String what) {
        if (!Menu.near(player, Maister.KOVAL)) return;
        ItemStack held = player.getMainHandItem();
        if (what.equals("up")) {
            int next = level(held) + 1;
            if (!weapon(held) || next > 3) return;
            if (player.getInventory().countItem(Items.IRON_INGOT) < next * 2) {
                player.displayClientMessage(Component.translatable("kozaky.smith.iron", next * 2), false);
                return;
            }
            if (!Menu.pay(player, next * 15)) return;
            player.getInventory().clearOrCountMatchingItems(s -> s.is(Items.IRON_INGOT), next * 2, player.inventoryMenu.getCraftSlots());
            improve(player, held, next);
        } else if (what.equals("fix")) {
            if (held.isDamaged() && Menu.pay(player, 5)) held.setDamageValue(0);
        } else if (Menu.pay(player, 5)) {
            player.getPersistentData().putLong("kozaky_anvil", player.level().getGameTime() + 3600);
            player.displayClientMessage(Component.translatable("kozaky.smith.rented"), false);
        }
    }

    // the marker runs back and forth, faster after every good blow
    private static int marker(Work work, int tick) {
        int step = (tick - work.start) * (3 + work.hits) / 4;
        int wave = step % (2 * (WIDTH - 1));
        return wave < WIDTH ? wave : 2 * (WIDTH - 1) - wave;
    }

    private static int half(Work work) { return Math.max(1, 3 - work.hits / 2); }

    static InteractionResult strike(Player player) {
        if (!(player instanceof ServerPlayer server)) return InteractionResult.SUCCESS;
        ItemStack held = player.getMainHandItem();
        Work work = WORK.get(player.getUUID());
        if (work == null) {
            if (player.getPersistentData().getLong("kozaky_anvil") < player.level().getGameTime()) {
                player.displayClientMessage(Component.translatable("kozaky.smith.norent"), true);
            } else if (!weapon(held) || level(held) >= 5) {
                player.displayClientMessage(Component.translatable("kozaky.smith.noweapon"), true);
            } else if (player.getInventory().countItem(Items.IRON_INGOT) < 2) {
                player.displayClientMessage(Component.translatable("kozaky.smith.iron", 2), true);
            } else {
                player.getInventory().clearOrCountMatchingItems(s -> s.is(Items.IRON_INGOT), 2, player.inventoryMenu.getCraftSlots());
                work = new Work();
                work.weapon = held;
                work.start = server.server.getTickCount();
                WORK.put(player.getUUID(), work);
            }
            return InteractionResult.CONSUME;
        }
        boolean good = held == work.weapon && Math.abs(marker(work, server.server.getTickCount()) - WIDTH / 2) <= half(work);
        if (good) work.hits++;
        else work.misses++;
        player.level().playSound(null, player.blockPosition(), good ? SoundEvents.ANVIL_USE : SoundEvents.ANVIL_LAND,
                SoundSource.PLAYERS, good ? 0.8F : 0.3F, good ? 1.0F + work.hits * 0.1F : 0.6F);
        if (work.hits >= 5) {
            WORK.remove(player.getUUID());
            improve(player, held, level(held) + 1);
        } else if (work.misses >= 3 || held != work.weapon) {
            WORK.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("kozaky.smith.failed"), false);
        }
        return InteractionResult.CONSUME;
    }

    @SubscribeEvent
    static void bar(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Work work = WORK.get(player.getUUID());
        if (work == null) return;
        int tick = player.server.getTickCount();
        if (tick - work.start > 600 || !player.isAlive()) {
            WORK.remove(player.getUUID());
            return;
        }
        int at = marker(work, tick);
        StringBuilder bar = new StringBuilder();
        for (int i = 0; i < WIDTH; i++) {
            bar.append(i == at ? "§f█" : Math.abs(i - WIDTH / 2) <= half(work) ? "§a▌" : "§8▌");
        }
        bar.append(" §e").append(work.hits).append("/5 §c").append(work.misses).append("/3");
        player.displayClientMessage(Component.literal(bar.toString()), true);
    }
}
