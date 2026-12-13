package io.github.opencubicchunks.cubicchunks.api.worldgen.structure;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.worldgen.CubePrimer;
import java.util.Random;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/structure/ICubicStructureGenerator.class */
public interface ICubicStructureGenerator {

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/structure/ICubicStructureGenerator$Handler.class */
    @FunctionalInterface
    public interface Handler {
        void generate(World world, Random random, CubePrimer cubePrimer, int i, int i2, int i3, CubePos cubePos);
    }

    void generate(World world, CubePrimer cubePrimer, CubePos cubePos);

    default void generate(World world, CubePrimer cube, CubePos cubePos, Handler handler, int range, int rangeY, int spacingBitCount, int spacingBitCountY) {
        Random rand = new Random(world.func_72905_C());
        long randXMul = rand.nextLong();
        long randYMul = rand.nextLong();
        long randZMul = rand.nextLong();
        int spacing = 1 << spacingBitCount;
        int spacingBits = spacing - 1;
        int spacingY = 1 << spacingBitCountY;
        int spacingBitsY = spacingY - 1;
        int radius = range | spacingBits;
        int radiusY = rangeY | spacingBitsY;
        int cubeXOriginBase = cubePos.getX() | spacingBits;
        int cubeYOriginBase = cubePos.getY() | spacingBitsY;
        int cubeZOriginBase = cubePos.getZ() | spacingBits;
        long randSeed = world.func_72905_C();
        int i = cubeXOriginBase - radius;
        while (true) {
            int xOrigin = i;
            if (xOrigin <= cubeXOriginBase + radius) {
                long randX = (((long) xOrigin) * randXMul) ^ randSeed;
                int i2 = cubeYOriginBase - radiusY;
                while (true) {
                    int yOrigin = i2;
                    if (yOrigin <= cubeYOriginBase + radiusY) {
                        long randY = (((long) yOrigin) * randYMul) ^ randX;
                        int i3 = cubeZOriginBase - radius;
                        while (true) {
                            int zOrigin = i3;
                            if (zOrigin <= cubeZOriginBase + radius) {
                                long randZ = (((long) zOrigin) * randZMul) ^ randY;
                                rand.setSeed(randZ);
                                handler.generate(world, rand, cube, xOrigin, yOrigin, zOrigin, cubePos);
                                i3 = zOrigin + spacing;
                            }
                        }
                        i2 = yOrigin + spacingY;
                    }
                }
                i = xOrigin + spacing;
            } else {
                return;
            }
        }
    }
}
