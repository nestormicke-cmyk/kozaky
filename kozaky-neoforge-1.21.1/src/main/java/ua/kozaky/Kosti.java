package ua.kozaky;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Dice: play against the innkeeper for two ducats. */
public class Kosti extends Item {
    public Kosti(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean inn = !level.getEntitiesOfClass(Chumak.class, player.getBoundingBox().inflate(6),
                    c -> c.getTags().contains("kozaky_shynkar")).isEmpty();
            if (!inn) {
                player.displayClientMessage(Component.translatable("kozaky.dice.noinn"), true);
            } else if (player.getInventory().countItem(Kozaky.DUKAT.get()) < 2) {
                player.displayClientMessage(Component.translatable("kozaky.dice.poor"), true);
            } else {
                int mine = 2 + level.random.nextInt(6) + level.random.nextInt(6);
                int his = 2 + level.random.nextInt(6) + level.random.nextInt(6);
                if (mine > his) {
                    ItemStack won = new ItemStack(Kozaky.DUKAT.get(), 2);
                    if (!player.getInventory().add(won)) player.drop(won, false);
                } else if (mine < his) {
                    player.getInventory().clearOrCountMatchingItems(s -> s.is(Kozaky.DUKAT.get()), 2, player.inventoryMenu.getCraftSlots());
                }
                player.displayClientMessage(Component.translatable(mine > his ? "kozaky.dice.win" : mine < his
                        ? "kozaky.dice.lose" : "kozaky.dice.draw", mine, his), false);
                player.getCooldowns().addCooldown(this, 40);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
