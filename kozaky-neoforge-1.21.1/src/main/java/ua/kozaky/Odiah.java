package ua.kozaky;

import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;

/** More clothes. */
public class Odiah {
    static net.neoforged.neoforge.registries.DeferredItem<ArmorItem> misiurka;

    static void register() {
        piece("svytka", "svytka", ArmorItem.Type.CHESTPLATE, 5);
        piece("zhupan_zelenyi", "zhupan_zelenyi", ArmorItem.Type.CHESTPLATE, 5);
        piece("korsetka", "korsetka", ArmorItem.Type.CHESTPLATE, 3);
        piece("sharovary_zeleni", "sharovary_zeleni", ArmorItem.Type.LEGGINGS, 4);
        piece("plakhta", "plakhta", ArmorItem.Type.LEGGINGS, 3);
        piece("postoly", "postoly", ArmorItem.Type.BOOTS, 1);
        piece("shapka_sira", "shapka_sira", ArmorItem.Type.HELMET, 2);
        piece("shapka_bila", "shapka_bila", ArmorItem.Type.HELMET, 2);
        piece("kolchuha", "kolchuha", ArmorItem.Type.CHESTPLATE, 7);
        piece("misiurka", "misiurka", ArmorItem.Type.HELMET, 3);
        piece("vyshyvanka", "vyshyvanka", ArmorItem.Type.CHESTPLATE, 3);
        piece("kontush", "kontush", ArmorItem.Type.CHESTPLATE, 6);
        piece("kozhukh", "kozhukh", ArmorItem.Type.CHESTPLATE, 5);
        piece("sharovary_syni", "syni", ArmorItem.Type.LEGGINGS, 4);
        piece("sharovary_chorni", "chorni", ArmorItem.Type.LEGGINGS, 4);
        piece("choboty_chervoni", "chervoni", ArmorItem.Type.BOOTS, 2);
    }

    private static void piece(String item, String look, ArmorItem.Type type, int defense) {
        DeferredHolder<ArmorMaterial, ArmorMaterial> material = Kozaky.MATERIALS.register(look, () -> new ArmorMaterial(
                Map.of(type, defense), 15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Kozaky.ID, look))), 0.0F, 0.0F));
        var made = Kozaky.ITEMS.register(item, () -> new ArmorItem(material, type, new Item.Properties().durability(type.getDurability(15))));
        if (item.equals("misiurka")) misiurka = made;
    }
}
