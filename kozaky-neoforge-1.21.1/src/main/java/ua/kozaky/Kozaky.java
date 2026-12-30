package ua.kozaky;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(Kozaky.ID)
public class Kozaky {
    public static final String ID = "kozaky";
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    static final DeferredHolder<ArmorMaterial, ArmorMaterial> CLOTH = MATERIALS.register("cossack", () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 5, ArmorItem.Type.LEGGINGS, 4, ArmorItem.Type.BOOTS, 2),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(ID, "cossack"))), 0.0F, 0.0F));

    static final DeferredItem<Item> SHABLIA = weapon("shablia", 3, -2.0F);
    static final DeferredItem<Item> BULAVA = weapon("bulava", 6, -3.1F);
    static final DeferredItem<Item> PERNACH = weapon("pernach", 4, -2.7F);
    static final DeferredItem<Item> BUNCHUK = ITEMS.register("bunchuk", () -> new Bunchuk(new Item.Properties().stacksTo(1)));
    static final DeferredItem<Item> SHAPKA = armor("shapka", ArmorItem.Type.HELMET);
    static final DeferredItem<Item> ZHUPAN = armor("zhupan", ArmorItem.Type.CHESTPLATE);
    static final DeferredItem<Item> SHAROVARY = armor("sharovary", ArmorItem.Type.LEGGINGS);
    static final DeferredItem<Item> CHOBOTY = armor("choboty", ArmorItem.Type.BOOTS);
    static final DeferredItem<Item> SALO = food("salo", 6, 0.8F);
    static final DeferredItem<Item> KULISH = food("kulish", 10, 0.7F);

    static final DeferredHolder<ArmorMaterial, ArmorMaterial> OTAMAN = MATERIALS.register("otaman", () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 7), 20, SoundEvents.ARMOR_EQUIP_LEATHER,
            () -> Ingredient.of(Items.GOLD_INGOT),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(ID, "otaman"))), 1.0F, 0.0F));
    static final DeferredItem<Item> OTAMAN_SHAPKA = ITEMS.register("otaman_shapka", () -> new ArmorItem(OTAMAN, ArmorItem.Type.HELMET,
            new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(25))));
    static final DeferredItem<Item> OTAMAN_ZHUPAN = ITEMS.register("otaman_zhupan", () -> new ArmorItem(OTAMAN, ArmorItem.Type.CHESTPLATE,
            new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(25))));
    static final DeferredItem<Item> BORSHCH = dish("borshch", 12);
    static final DeferredItem<Item> VARENYKY = dish("varenyky", 9);
    static final DeferredItem<Item> UZVAR = dish("uzvar", 4);
    static final DeferredItem<Item> KULI = ITEMS.registerSimpleItem("kuli", new Item.Properties());
    static final DeferredItem<Item> PISTOL = ITEMS.register("pistol", () -> new GeoPistol(new Item.Properties().durability(200), 9.0F, 24, 60));
    static final DeferredItem<Item> MUSHKET = ITEMS.register("mushket", () -> new GeoPistol(new Item.Properties().durability(250), 16.0F, 64, 100));
    static final DeferredItem<Item> LIULKA = ITEMS.register("liulka", () -> new Toy(new Item.Properties().stacksTo(1), false));
    static final DeferredItem<Item> BANDURA = ITEMS.register("bandura", () -> new Bandura(new Item.Properties().stacksTo(1)));

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static {
        brew("glechyk", SoundType.DECORATED_POT, Block.box(3, 0, 3, 13, 14, 13), () -> Items.MILK_BUCKET, "ryazhanka");
        brew("bochka", SoundType.WOOD, Block.box(1, 0, 1, 15, 16, 15), () -> Items.BREAD, "kvas");
        var oven = BLOCKS.register("pich", () -> new Pich(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.STONE).noOcclusion(),
                () -> BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ID, "boroshno")),
                () -> BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ID, "palianytsia"))));
        ITEMS.registerSimpleBlockItem("pich", oven);
        brew("zhorna", SoundType.STONE, Block.box(1, 0, 1, 15, 11, 15), () -> Items.WHEAT, "boroshno");
        brew("sushka", SoundType.WOOD, Block.box(1, 0, 6, 15, 16, 10), () -> Items.COD, "taranya");
        brew("kazan", SoundType.METAL, Block.box(2, 0, 2, 14, 11, 14), () -> Items.PORKCHOP, "kulish");
        var lava = BLOCKS.register("lava", () -> new Bench(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOD).noOcclusion()));
        ITEMS.registerSimpleBlockItem("lava", lava);
    }

    static void brew(String name, SoundType sound, VoxelShape shape, Supplier<Item> input, String output) {
        var block = BLOCKS.register(name, () -> new Brew(BlockBehaviour.Properties.of().strength(1.0F).sound(sound).noOcclusion(),
                shape, input, () -> BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(ID, output))));
        ITEMS.registerSimpleBlockItem(name, block);
    }

    static {
        var drums = BLOCKS.register("litavry", () -> new Litavry(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.METAL).noOcclusion()));
        ITEMS.registerSimpleBlockItem("litavry", drums);
        var target = BLOCKS.register("mishen", () -> new Mishen(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion()));
        ITEMS.registerSimpleBlockItem("mishen", target);
    }

    static {
        var mound = BLOCKS.registerSimpleBlock("kurhan", BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.GRAVEL).noOcclusion());
        ITEMS.registerSimpleBlockItem("kurhan", mound);
        var cart = BLOCKS.register("viz", () -> new Viz(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion()));
        ITEMS.registerSimpleBlockItem("viz", cart);
    }

    static {
        var lamp = BLOCKS.register("kahanets", () -> new Kahanets(BlockBehaviour.Properties.of().strength(0.4F)
                .sound(SoundType.DECORATED_POT).noOcclusion().lightLevel(state ->
                        state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 15 : 0)));
        ITEMS.registerSimpleBlockItem("kahanets", lamp);
    }

    static {
        var pipe = BLOCKS.register("komyn", () -> new Komyn(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.STONE).noOcclusion()));
        ITEMS.registerSimpleBlockItem("komyn", pipe);
    }

    static void decor(String name, SoundType sound) {
        var block = BLOCKS.registerSimpleBlock(name, BlockBehaviour.Properties.of().strength(1.0F).sound(sound).noOcclusion());
        ITEMS.registerSimpleBlockItem(name, block);
    }

    static final DeferredItem<Item> SEREZHKA = ITEMS.registerSimpleItem("serezhka", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> PERSTEN = ITEMS.registerSimpleItem("persten", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> KHREST = ITEMS.registerSimpleItem("khrest", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> KYSET = ITEMS.registerSimpleItem("kyset", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> POROKHIVNYTSIA = ITEMS.registerSimpleItem("porokhivnytsia", new Item.Properties().stacksTo(1));

    static final DeferredItem<Item> KVAS = dish("kvas", 4);
    static final DeferredItem<Item> RYAZHANKA = dish("ryazhanka", 6);

    static final DeferredItem<Item> ARKAN = ITEMS.register("arkan", () -> new Arkan(new Item.Properties().stacksTo(1)));
    static final DeferredItem<Item> SPYS = ITEMS.register("spys", () -> new Spys(new Item.Properties()
            .attributes(SwordItem.createAttributes(Tiers.IRON, 4, -3.0F).withModifierAdded(
                    net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                            ResourceLocation.fromNamespaceAndPath(ID, "spys_reach"), 1.5,
                            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                    net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND))));

    static final DeferredItem<Item> DUKAT = ITEMS.registerSimpleItem("dukat", new Item.Properties());
    static final DeferredItem<Item> HRAMOTA = ITEMS.register("hramota", () -> new Hramota(new Item.Properties().stacksTo(16)));

    static final DeferredItem<Item> HALUSHKY = dish("halushky", 8);
    static final DeferredItem<Item> SIL = ITEMS.registerSimpleItem("sil", new Item.Properties());
    static final DeferredItem<Item> TARANYA = ITEMS.registerSimpleItem("taranya", new Item.Properties().food(
            new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build()));

    static final DeferredItem<Item> NAMYSTO = ITEMS.registerSimpleItem("namysto", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> POIAS = ITEMS.registerSimpleItem("poias", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> TORBA = ITEMS.register("torba", () -> new ItemNameBlockItem(Torba.BAG.get(), new Item.Properties().stacksTo(1)
            .component(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY)));
    static final DeferredItem<Item> SULIIA = ITEMS.registerSimpleItem("suliia", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> PIDKOVA = ITEMS.register("pidkova", () -> new Pidkova(new Item.Properties().stacksTo(16)));

    static final DeferredItem<Item> HOLUBTSI = dish("holubtsi", 9);
    static final DeferredItem<Item> PAMPUSHKY = dish("pampushky", 7);
    static final DeferredItem<Item> BRYL = ITEMS.registerSimpleItem("bryl", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> VINOK = ITEMS.registerSimpleItem("vinok", new Item.Properties().stacksTo(1));

    static {
        ITEMS.register("skrynia", () -> new ItemNameBlockItem(Torba.CHEST.get(), new Item.Properties()
                .component(net.minecraft.core.component.DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY)));
        var table = Food.BLOCKS.registerSimpleBlock("stil", BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOD).noOcclusion());
        ITEMS.registerSimpleBlockItem("stil", table);
    }

    static final DeferredItem<Item> PALIANYTSIA = dish("palianytsia", 8);
    static final DeferredItem<Item> KOSA = weapon("kosa", 4, -2.9F);
    static final DeferredItem<Item> KELEP = weapon("kelep", 5, -3.0F);
    static final DeferredItem<Item> NAHAIKA = ITEMS.register("nahaika", () -> new Nahaika(new Item.Properties().stacksTo(1)));

    static {
        ITEMS.register("plan", () -> new Mazanka.Plan(new Item.Properties().stacksTo(16)));
        var fence = Food.BLOCKS.register("tyn", () -> new net.minecraft.world.level.block.FenceBlock(
                BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOD)));
        ITEMS.registerSimpleBlockItem("tyn", fence);
    }

    static final DeferredItem<Item> BOROSHNO = ITEMS.registerSimpleItem("boroshno", new Item.Properties());

    static final DeferredItem<Item> YATAGAN = weapon("yatagan", 4, -2.1F);
    static final DeferredItem<Item> BERDYSH = weapon("berdysh", 7, -3.2F);
    static final DeferredItem<Item> CHEKAN = weapon("chekan", 5, -2.8F);
    static final DeferredItem<Item> TALER = ITEMS.registerSimpleItem("taler", new Item.Properties());
    static final DeferredItem<Item> TIUTIUN = ITEMS.registerSimpleItem("tiutiun", new Item.Properties());
    static final DeferredItem<Item> SUKHARI = ITEMS.registerSimpleItem("sukhari", new Item.Properties().food(
            new FoodProperties.Builder().nutrition(4).saturationModifier(0.5F).fast().build()));
    static final DeferredItem<Item> ZILLIA = ITEMS.registerSimpleItem("zillia", new Item.Properties().stacksTo(8).food(
            new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).alwaysEdible()
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.REGENERATION, 200, 1), 1.0F).build()));
    static final DeferredItem<Item> KAZNA = ITEMS.register("kazna", () -> new Kazna(new Item.Properties().stacksTo(16)));

    static final DeferredItem<Item> KALKAN = ITEMS.register("kalkan", () -> new Kalkan(new Item.Properties().durability(400)));
    static final DeferredItem<Item> LUK = ITEMS.register("luk", () -> new BowItem(new Item.Properties().durability(500)));
    static final DeferredItem<Item> SULYTSIA = ITEMS.register("sulytsia", () -> new Sulytsia(new Item.Properties().stacksTo(16)));
    static final DeferredItem<Item> ZIRKA = ITEMS.register("zirka", () -> new Zirka(new Item.Properties().stacksTo(1)));
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> CLOTH_HORSE = MATERIALS.register("popona", () -> new ArmorMaterial(
            Map.of(ArmorItem.Type.BODY, 7), 1, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.RED_WOOL),
            List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(ID, "popona"))), 0.0F, 0.0F));
    static final DeferredItem<Item> POPONA = ITEMS.register("popona", () -> new AnimalArmorItem(CLOTH_HORSE,
            AnimalArmorItem.BodyType.EQUESTRIAN, false, new Item.Properties().stacksTo(1)));

    static {
        Food.BLOCKS.register("harmata", () -> new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().strength(1.0F).noOcclusion()));
        Food.BLOCKS.register("harmata_stvol", () -> new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().strength(1.0F).noOcclusion()));
        var flag = Food.BLOCKS.register("prapor", () -> new Prapor(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOD).noOcclusion()));
        ITEMS.registerSimpleBlockItem("prapor", flag);
    }

    static final DeferredItem<Item> HARMATA = ITEMS.register("harmata", () -> new Harmata(new Item.Properties().stacksTo(1)));

    static final DeferredItem<Item> OBEREH_KULI = ITEMS.registerSimpleItem("obereh_kuli", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> OBEREH_BII = ITEMS.registerSimpleItem("obereh_bii", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> OBEREH_KIN = ITEMS.registerSimpleItem("obereh_kin", new Item.Properties().stacksTo(1));
    static final DeferredItem<Item> KOSTI = ITEMS.register("kosti", () -> new Kosti(new Item.Properties().stacksTo(1)));
    static final DeferredItem<Item> CHAIKA = ITEMS.register("chaika", () -> new ChaikaItem(new Item.Properties().stacksTo(1)));

    static {
        Food.BLOCKS.register("chaika_model", () -> new net.minecraft.world.level.block.Block(BlockBehaviour.Properties.of().noOcclusion()));
        var hive = Food.BLOCKS.register("vulyk", () -> new Brew(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOD).noOcclusion(),
                net.minecraft.world.level.block.Block.box(2, 0, 2, 14, 15, 14), () -> Items.DANDELION, () -> Items.HONEY_BOTTLE));
        ITEMS.registerSimpleBlockItem("vulyk", hive);
    }

    static {
        var anvil = Food.BLOCKS.register("kovadlo", () -> new Kovadlo(BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.METAL).noOcclusion()));
        ITEMS.registerSimpleBlockItem("kovadlo", anvil);
    }

    static DeferredItem<Item> dish(String name, int nutrition) {
        var block = Food.register(name, nutrition, 0.7F);
        return ITEMS.register(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties().stacksTo(16)
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(0.7F)
                        .usingConvertsTo(Items.BOWL).build())));
    }

    static DeferredItem<Item> weapon(String name, int damage, float speed) {
        return ITEMS.register(name, () -> new SwordItem(Tiers.IRON,
                new Item.Properties().attributes(SwordItem.createAttributes(Tiers.IRON, damage, speed))));
    }

    static DeferredItem<Item> armor(String name, ArmorItem.Type type) {
        Holder<ArmorMaterial> material = CLOTH;
        return ITEMS.register(name, () -> new ArmorItem(material, type,
                new Item.Properties().durability(type.getDurability(15))));
    }

    static DeferredItem<Item> food(String name, int nutrition, float saturation) {
        var block = Food.register(name, nutrition, saturation);
        return ITEMS.register(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties().food(
                new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build())));
    }

    public Kozaky(IEventBus bus) {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.EntityTickEvent.Post e) -> {
            var seat = e.getEntity();
            if (!seat.level().isClientSide && seat.getTags().contains("kozaky_seat") && seat.tickCount > 5 && !seat.isVehicle()) seat.discard();
        });
        bus.addListener((net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent e) ->
                e.registrar("1").playToServer(Shoot.TYPE, Shoot.CODEC, (packet, context) -> context.enqueueWork(() -> {
                    var player = context.player();
                    if (player.getVehicle() instanceof Garmata cannon) cannon.fire(player);
                    else if (player.getMainHandItem().getItem() instanceof Gun gun) gun.shoot(player.level(), player);
                })));
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.kozaky"))
                .icon(() -> new ItemStack(BULAVA.get()))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
        MATERIALS.register(bus);
        BLOCKS.register(bus);
        Odiah.register();
        Dakh.load();
        Napii.load();
        Sporudy.load();
        Mazanka.FEATURES.register(bus);
        Food.BLOCKS.register(bus);
        Torba.ENTITIES.register(bus);
        Sounds.ALL.register(bus);
        Chumak.TYPE.getId();
        Moskovyt.TYPE.getId();
        Garmata.TYPE.getId();
        Yadro.TYPE.getId();
        Chaika.TYPE.getId();
        Maister.KOVAL.getId();
        VizCart.TYPE.getId();
        Ordynets.TYPES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
