package io.github.opencubicchunks.cubicchunks.world.level.cube;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Verifies {@code undergroundOreDensity} scales the deep ore-vein pass deterministically. */
class CubeOreDensityTest {
    private static final long SEED = 0x5EEDL;

    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        SharedConstants.IS_RUNNING_IN_IDE = true;
    }

    @Test
    void zeroDensityDisablesVeinsAndHigherDensityAddsMore() {
        int none = countOres(0.0D);
        int base = countOres(1.0D);
        int half = countOres(0.5D);
        int high = countOres(5.0D);

        assertEquals(0, none, "0.0x density must place no veins");
        assertTrue(base > 0, "1.0x density must place the default veins");
        assertTrue(half > 0, "0.5x density should still place some veins");
        assertTrue(half < base, "0.5x density should place fewer veins than 1.0x");
        assertTrue(high > base, "5.0x density should place more veins than 1.0x");
    }

    private static int countOres(double density) {
        int count = 0;
        for (int y = -520; y <= -500; y++) {
            for (int x = 0; x < 64; x++) {
                for (int z = 0; z < 64; z++) {
                    BlockState state = CubeMap.pickUnderground(y, x, z, SEED, density);
                    if (state != null && isOre(state.getBlock())) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    private static boolean isOre(Block block) {
        return block.getDescriptionId().endsWith("_ore");
    }
}
