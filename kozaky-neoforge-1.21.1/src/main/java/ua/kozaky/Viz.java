package ua.kozaky;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A chumak cart: pay three ducats, get some goods. */
public class Viz extends Block {
    public Viz(Properties props) { super(props); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Kozaky.DUKAT.get()) || stack.getCount() < 3) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            List<Item> goods = List.of(Kozaky.SALO.get(), Kozaky.KULI.get(), Kozaky.KVAS.get(), Kozaky.VARENYKY.get(),
                    Kozaky.HRAMOTA.get(), Kozaky.LIULKA.get(), Kozaky.SHAPKA.get(), Kozaky.ARKAN.get());
            Item item = goods.get(level.random.nextInt(goods.size()));
            int count = item == Kozaky.KULI.get() ? 8 : 1;
            if (!player.getAbilities().instabuild) stack.shrink(3);
            ItemStack bought = new ItemStack(item, count);
            player.displayClientMessage(Component.translatable("kozaky.bought", item.getDescription()), true);
            if (!player.getInventory().add(bought)) player.drop(bought, false);
            level.playSound(null, pos, SoundEvents.VILLAGER_YES, SoundSource.BLOCKS, 1.0F, 0.8F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) player.displayClientMessage(Component.translatable("kozaky.viz"), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
