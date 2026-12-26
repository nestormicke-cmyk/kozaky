package ua.kozaky;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Errands: shift + right click a chumak. */
@EventBusSubscriber(modid = Kozaky.ID)
public class Quests {
    // item (null = defeat raiders), amount, reward in ducats
    private record Task(Item item, int count, int reward) {}

    private static final Task[] TASKS = {
        new Task(Items.WHEAT, 24, 5), new Task(Items.LEATHER, 8, 6), new Task(Items.IRON_INGOT, 6, 7),
        new Task(Items.BREAD, 8, 4), new Task(Items.COD, 6, 5), new Task(Items.PORKCHOP, 8, 5),
        new Task(null, 5, 12), new Task(null, 15, 32),
        new Task(Items.COAL, 16, 5), new Task(Items.STRING, 10, 5), new Task(Items.APPLE, 8, 6),
        new Task(Items.OAK_LOG, 24, 4), new Task(Items.SUGAR, 12, 5), new Task(Items.GUNPOWDER, 8, 9),
        new Task(Items.GOLD_INGOT, 5, 14), new Task(null, 30, 70)
    };

    private static CompoundTag data(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag kept = root.getCompound(Player.PERSISTED_NBT_TAG);
        root.put(Player.PERSISTED_NBT_TAG, kept);
        return kept;
    }

    static void talk(Player player) {
        CompoundTag data = data(player);
        int id = data.getInt("kozaky_quest") - 1;
        if (id < 0) {
            id = player.getRandom().nextInt(TASKS.length);
            data.putInt("kozaky_quest", id + 1);
            data.putInt("kozaky_kills", 0);
            say(player, Component.translatable("kozaky.quest." + id).withStyle(ChatFormatting.GOLD));
            return;
        }
        Task task = TASKS[id];
        int have = task.item() == null ? data.getInt("kozaky_kills") : player.getInventory().countItem(task.item());
        if (have < task.count()) {
            say(player, Component.translatable("kozaky.quest." + id));
            say(player, Component.translatable("kozaky.quest.progress", have, task.count()));
            return;
        }
        if (task.item() != null) {
            player.getInventory().clearOrCountMatchingItems(s -> s.is(task.item()), task.count(), player.inventoryMenu.getCraftSlots());
        }
        give(player, new ItemStack(Kozaky.DUKAT.get(), task.reward()));
        if (player.getRandom().nextInt(4) == 0) {
            Item[] gifts = {Kozaky.PERSTEN.get(), Kozaky.NAMYSTO.get(), Kozaky.POIAS.get(), Kozaky.PIDKOVA.get()};
            give(player, new ItemStack(gifts[player.getRandom().nextInt(gifts.length)]));
        }
        data.putInt("kozaky_quest", 0);
        say(player, Component.translatable("kozaky.quest.done", task.reward()).withStyle(ChatFormatting.GREEN));
    }

    private static void say(Player player, Component text) { player.displayClientMessage(text, false); }

    private static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    @SubscribeEvent
    static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof Ordynets && event.getSource().getEntity() instanceof Player player) {
            CompoundTag data = data(player);
            data.putInt("kozaky_kills", data.getInt("kozaky_kills") + 1);
        }
    }
}
