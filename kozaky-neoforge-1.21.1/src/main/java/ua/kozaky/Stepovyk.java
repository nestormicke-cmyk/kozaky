package ua.kozaky;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Custom world generators (such as Earth Platform) skip biome features, so in those
 * dimensions places are built while players travel: one try per 128x128 cell.
 */
@EventBusSubscriber(modid = Kozaky.ID)
public class Stepovyk {
    private static final int CELL = 128;

    static class Cells extends SavedData {
        final java.util.Set<Long> done = new java.util.HashSet<>();

        static Cells load(CompoundTag tag, HolderLookup.Provider registries) {
            Cells cells = new Cells();
            for (long key : tag.getLongArray("done")) cells.done.add(key);
            return cells;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putLongArray("done", done.stream().mapToLong(Long::longValue).toArray());
            return tag;
        }
    }

    static boolean custom(ServerLevel level) {
        var dimension = level.dimension();
        return dimension != Level.OVERWORLD && dimension != Level.NETHER && dimension != Level.END;
    }

    @SubscribeEvent
    static void travel(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 0) return;
        ServerLevel level = player.serverLevel();
        if (!custom(level)) return;
        Cells cells = level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Cells::new, Cells::load), "kozaky_cells");
        var random = level.getRandom();
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = 56 + random.nextInt(48);
        int x = player.getBlockX() + (int) (Math.cos(angle) * distance);
        int z = player.getBlockZ() + (int) (Math.sin(angle) * distance);
        long key = BlockPos.asLong(Math.floorDiv(x, CELL), 0, Math.floorDiv(z, CELL));
        if (cells.done.contains(key)) return;
        BlockPos ground = ground(level, x, player.getBlockY(), z);
        if (ground == null) return;
        int roll = random.nextInt(100);
        String kind = roll < 40 ? "mazanka" : roll < 55 ? "khutir" : roll < 68 ? "mlyn" : roll < 80 ? "stan"
                : roll < 84 ? "sich" : roll < 90 ? "kurhan" : "pole";
        if (!kind.isEmpty() && !place(level, kind, ground)) return;
        cells.done.add(key);
        cells.setDirty();
    }

    // the highest ground block near the player height, or null if not loaded
    private static BlockPos ground(ServerLevel level, int x, int y, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, y + 24, z);
        if (!level.isLoaded(pos)) return null;
        for (int i = 0; i < 48; i++, pos.move(0, -1, 0)) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !Mazanka.vegetation(state)) return natural(state) ? pos.immutable() : null;
        }
        return null;
    }

    private static boolean natural(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND);
    }

    // only untouched flat land, so that nobody's buildings are ever replaced
    private static boolean untouched(ServerLevel level, BlockPos o, int x0, int x1, int z0, int z1) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
            if (!level.isLoaded(o.offset(x, 0, z))) return false;
            BlockState floor = level.getBlockState(o.offset(x, 0, z));
            if (!natural(floor) && !(Mazanka.vegetation(floor) && natural(level.getBlockState(o.offset(x, -1, z))))) return false;
            BlockState above = level.getBlockState(o.offset(x, 1, z));
            if (!natural(above) && !Mazanka.vegetation(above)) return false;
            for (int y = 2; y <= 8; y++) if (!Mazanka.vegetation(level.getBlockState(o.offset(x, y, z)))) return false;
        }
        return true;
    }

    private static boolean place(ServerLevel level, String kind, BlockPos ground) {
        return switch (kind) {
            case "mazanka" -> Mazanka.build(level, ground.offset(-5, 0, -3));
            case "khutir" -> {
                int roll = level.getRandom().nextInt(100);
                yield Mista.build(level, ground, roll < 50 ? 1 : roll < 82 ? 2 : 3);
            }
            case "sich" -> Krasa.sich(level, ground);
            case "pole" -> {
                Krasa.fields(level, ground, 28 + level.getRandom().nextInt(24));
                yield true;
            }
            case "stan" -> untouched(level, ground, -13, 13, -13, 13) && Sporudy.build(kind, level, ground);
            case "mlyn" -> untouched(level, ground, -7, 7, -5, 5) && Sporudy.build(kind, level, ground);
            default -> level.setBlock(ground.above(), BuiltInRegistries.BLOCK.get(
                    ResourceLocation.fromNamespaceAndPath(Kozaky.ID, "kurhan")).defaultBlockState(), 3);
        };
    }
}
