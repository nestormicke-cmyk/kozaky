package ua.kozaky;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Smith, herbalist woman and master of games: each opens a menu in the chat. */
public class Maister extends Chumak {
    static final DeferredHolder<EntityType<?>, EntityType<Maister>> KOVAL = register("koval"), ZNAKHARKA = register("znakharka"),
            SUDIA = register("sudia"),
            KOBZAR = register("kobzar"), PIP = register("pip"), VOROZHKA = register("vorozhka"), PYSAR = register("pysar");

    private static DeferredHolder<EntityType<?>, EntityType<Maister>> register(String name) {
        return Ordynets.TYPES.register(name, () -> EntityType.Builder.<Maister>of(Maister::new, MobCategory.CREATURE)
                .sized(0.6F, 1.95F).build(name));
    }

    public Maister(EntityType<? extends Maister> type, Level level) { super(type, level); }

    static Maister spawn(net.minecraft.world.level.ServerLevelAccessor level, DeferredHolder<EntityType<?>, EntityType<Maister>> type,
            net.minecraft.core.BlockPos at) {
        Maister person = type.get().create(level.getLevel());
        if (person == null) return null;
        person.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 0);
        person.getPersistentData().putLong("kozaky_home", at.asLong());
        person.setCustomName(net.minecraft.network.chat.Component.translatable("entity.kozaky." + type.getId().getPath()));
        person.setCustomNameVisible(true);
        person.setPersistenceRequired();
        level.addFreshEntity(person);
        return person;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!level().isClientSide && hand == InteractionHand.MAIN_HAND && !Stosunky.enemy(player)) {
            if (getType() == KOVAL.get()) Kuznia.menu(player);
            else if (getType() == ZNAKHARKA.get()) Znakhar.menu(player);
            else if (getType() == SUDIA.get()) Zmahannia.menu(player);
            else Liudy.menu(player, getType());
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
}
