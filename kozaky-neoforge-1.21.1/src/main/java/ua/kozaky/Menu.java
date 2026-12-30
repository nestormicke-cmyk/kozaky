package ua.kozaky;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Clickable chat lines and payment. */
public class Menu {
    static void title(Player player, String key) {
        player.displayClientMessage(Component.translatable(key).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
    }

    static void button(Player player, Component text, String command) {
        player.displayClientMessage(Component.literal(" ▶ ").append(text).withStyle(style -> style
                .withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/kk " + command))), false);
    }

    static boolean near(Player player, DeferredHolder<?, ?> type) {
        return !player.level().getEntitiesOfClass(Maister.class, player.getBoundingBox().inflate(8),
                m -> m.getType() == type.get()).isEmpty();
    }

    static boolean pay(Player player, int ducats) {
        if (player.getInventory().countItem(Kozaky.DUKAT.get()) < ducats) {
            player.displayClientMessage(Component.translatable("kozaky.poor", ducats), false);
            return false;
        }
        player.getInventory().clearOrCountMatchingItems(s -> s.is(Kozaky.DUKAT.get()), ducats, player.inventoryMenu.getCraftSlots());
        return true;
    }

    static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }
}
