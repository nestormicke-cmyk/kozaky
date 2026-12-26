package ua.kozaky;

import net.minecraft.world.entity.Entity;

/** Features that stay the same for one creature, on both sides. */
class Looks {
    static int pick(Entity entity, int salt, int count) {
        return Math.floorMod((int) (entity.getUUID().getLeastSignificantBits() >>> salt), count);
    }

    static boolean smokes(Entity entity) { return pick(entity, 16, 5) < 2; }
}
