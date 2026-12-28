package ua.kozaky;

import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What can lie in a chest: a different handful every time. */
public class Skarby {
    private record Find(Item item, int max, int weight) {}

    private static List<Find> pool() {
        return List.of(
                new Find(Items.BREAD, 4, 10), new Find(Items.WHEAT, 16, 8), new Find(Items.APPLE, 5, 8), new Find(Items.EGG, 6, 5),
                new Find(Items.STRING, 6, 5), new Find(Items.LEATHER, 5, 6), new Find(Items.FEATHER, 8, 4), new Find(Items.PAPER, 6, 4),
                new Find(Items.ARROW, 16, 6), new Find(Items.GUNPOWDER, 8, 5), new Find(Items.FLINT, 4, 4), new Find(Items.COAL, 9, 6),
                new Find(Items.IRON_INGOT, 5, 6), new Find(Items.IRON_NUGGET, 14, 5), new Find(Items.GOLD_INGOT, 3, 3),
                new Find(Items.EMERALD, 3, 2), new Find(Items.DIAMOND, 1, 1), new Find(Items.HONEY_BOTTLE, 2, 3),
                new Find(Items.COOKED_BEEF, 3, 4), new Find(Items.CANDLE, 3, 3), new Find(Items.BOOK, 2, 3), new Find(Items.COMPASS, 1, 1),
                new Find(Items.CLOCK, 1, 1), new Find(Items.SPYGLASS, 1, 1), new Find(Items.SADDLE, 1, 2), new Find(Items.NAME_TAG, 1, 1),
                new Find(Items.LEAD, 2, 3), new Find(Items.BOW, 1, 2), new Find(Items.FISHING_ROD, 1, 2), new Find(Items.SHEARS, 1, 2),
                new Find(Items.GOLDEN_APPLE, 1, 1), new Find(Items.MUSIC_DISC_CAT, 1, 1),
                new Find(Kozaky.DUKAT.get(), 9, 9), new Find(Kozaky.TALER.get(), 2, 2), new Find(Kozaky.KULI.get(), 10, 5),
                new Find(Kozaky.SIL.get(), 4, 5), new Find(Kozaky.TARANYA.get(), 3, 5), new Find(Kozaky.SALO.get(), 2, 5),
                new Find(Kozaky.SUKHARI.get(), 6, 6), new Find(Kozaky.TIUTIUN.get(), 5, 5), new Find(Kozaky.ZILLIA.get(), 2, 3),
                new Find(Kozaky.KHREST.get(), 1, 2), new Find(Kozaky.NAMYSTO.get(), 1, 2), new Find(Kozaky.PERSTEN.get(), 1, 1),
                new Find(Kozaky.LIULKA.get(), 1, 2), new Find(Kozaky.PIDKOVA.get(), 2, 2), new Find(Kozaky.HRAMOTA.get(), 1, 1),
                new Find(Kozaky.YATAGAN.get(), 1, 1), new Find(Kozaky.CHEKAN.get(), 1, 1), new Find(Kozaky.PISTOL.get(), 1, 1),
                new Find(Odiah.misiurka.get(), 1, 1), new Find(Kozaky.KAZNA.get(), 1, 2), new Find(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "horilka")), 2, 3), new Find(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "medovukha")), 2, 3), new Find(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "pyvo")), 2, 3), new Find(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "nalyvka")), 2, 3), new Find(Kozaky.SULYTSIA.get(), 6, 3), new Find(Kozaky.KALKAN.get(), 1, 1),
                new Find(Kozaky.LUK.get(), 1, 1), new Find(Kozaky.POPONA.get(), 1, 1), new Find(Kozaky.ZIRKA.get(), 1, 1));
    }

    static void fill(Container chest, RandomSource random) {
        List<Find> pool = pool();
        int total = pool.stream().mapToInt(Find::weight).sum();
        for (int n = 3 + random.nextInt(7); n > 0; n--) {
            int roll = random.nextInt(total);
            for (Find find : pool) {
                roll -= find.weight();
                if (roll < 0) {
                    chest.setItem(random.nextInt(chest.getContainerSize()), new ItemStack(find.item(), 1 + random.nextInt(find.max())));
                    break;
                }
            }
        }
    }
}
