package ua.kozaky;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

/** Puts a cannon on the ground. */
public class Harmata extends Item {
    public Harmata(Properties props) { super(props); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        if (!level.isClientSide) {
            var at = context.getClickedPos().relative(context.getClickedFace());
            Garmata cannon = Garmata.TYPE.get().create(level);
            if (cannon == null) return InteractionResult.FAIL;
            cannon.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, context.getRotation(), 0);
            level.addFreshEntity(cannon);
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
