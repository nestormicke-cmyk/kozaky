package ua.kozaky;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The carol star: once a day villagers treat the singer. */
public class Zirka extends Item {
    public Zirka(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            var data = Stosunky.data(player);
            long day = level.getDayTime() / 24000 + 1;
            var hosts = level.getEntitiesOfClass(Chumak.class, player.getBoundingBox().inflate(10));
            if (hosts.isEmpty()) {
                player.displayClientMessage(Component.translatable("kozaky.carol.nobody"), true);
            } else if (data.getLong("kozaky_carol") == day) {
                player.displayClientMessage(Component.translatable("kozaky.carol.done"), true);
            } else {
                data.putLong("kozaky_carol", day);
                List<Item> treats = List.of(Kozaky.PAMPUSHKY.get(), Kozaky.VARENYKY.get(), Kozaky.SALO.get(),
                        Kozaky.DUKAT.get(), Kozaky.PALIANYTSIA.get(), Kozaky.UZVAR.get());
                for (int i = 0; i < Math.min(4, hosts.size() + 1); i++) {
                    ItemStack gift = new ItemStack(treats.get(level.random.nextInt(treats.size())), 1 + level.random.nextInt(2));
                    if (!player.getInventory().add(gift)) player.drop(gift, false);
                }
                Stosunky.add(player, 3);
                level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 2.0F, 1.0F);
                player.displayClientMessage(Component.translatable("kozaky.carol.thanks"), false);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
