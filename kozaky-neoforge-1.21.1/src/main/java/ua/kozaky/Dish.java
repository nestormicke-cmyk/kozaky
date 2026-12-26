package ua.kozaky;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/** Food in the hand is eaten as usual; shift + right click puts it on the table. */
public class Dish extends ItemNameBlockItem {
    public Dish(Block block, Properties props) { super(block, props); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        if (player != null && !player.isShiftKeyDown()) return InteractionResult.PASS;
        return super.useOn(context);
    }
}
