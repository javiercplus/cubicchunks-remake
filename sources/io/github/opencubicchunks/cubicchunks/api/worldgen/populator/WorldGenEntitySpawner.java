package io.github.opencubicchunks.cubicchunks.api.worldgen.populator;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import java.util.List;
import java.util.Random;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldEntitySpawner;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.common.eventhandler.Event;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/WorldGenEntitySpawner.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class WorldGenEntitySpawner {
    public static void initialWorldGenSpawn(WorldServer world, Biome biome, int blockX, int blockY, int blockZ, int sizeX, int sizeY, int sizeZ, Random random) {
        List<Biome.SpawnListEntry> spawnList = biome.func_76747_a(EnumCreatureType.CREATURE);
        if (spawnList.isEmpty()) {
            return;
        }
        while (random.nextFloat() < biome.func_76741_f()) {
            Biome.SpawnListEntry currEntry = WeightedRandom.func_76271_a(world.field_73012_v, spawnList);
            int groupCount = MathHelper.func_76136_a(random, currEntry.field_76301_c, currEntry.field_76299_d);
            IEntityLivingData data = null;
            int randX = blockX + random.nextInt(sizeX);
            int randZ = blockZ + random.nextInt(sizeZ);
            for (int i = 0; i < groupCount; i++) {
                for (int j = 0; j < 4; j++) {
                    randX += random.nextInt(5) - random.nextInt(5);
                    int iNextInt = randZ + (random.nextInt(5) - random.nextInt(5));
                    while (true) {
                        randZ = iNextInt;
                        if (randX >= blockX && randX < blockX + sizeX && randZ >= blockZ && randZ < blockZ + sizeZ) {
                            break;
                        }
                        randX = (randX + random.nextInt(5)) - random.nextInt(5);
                        iNextInt = (randZ + random.nextInt(5)) - random.nextInt(5);
                    }
                    BlockPos pos = ((ICubicWorld) world).findTopBlock(new BlockPos(randX, blockY + sizeY + 8, randZ), blockY, (blockY + sizeY) - 1, ICubicWorld.SurfaceType.SOLID);
                    if (pos != null && WorldEntitySpawner.func_180267_a(EntityLiving.SpawnPlacementType.ON_GROUND, world, pos)) {
                        try {
                            EntityLiving spawnedEntity = currEntry.newInstance(world);
                            spawnedEntity.func_70012_b(((double) randX) + 0.5d, pos.func_177956_o(), ((double) randZ) + 0.5d, random.nextFloat() * 360.0f, 0.0f);
                            Event.Result forgeCanSpawn = ForgeEventFactory.canEntitySpawn(spawnedEntity, world, randX + 0.5f, pos.func_177956_o(), randZ + 0.5f, (MobSpawnerBaseLogic) null);
                            if (forgeCanSpawn == Event.Result.DENY) {
                                spawnedEntity.func_70106_y();
                            } else {
                                world.func_72838_d(spawnedEntity);
                                data = spawnedEntity.func_180482_a(world.func_175649_E(new BlockPos(spawnedEntity)), data);
                                break;
                            }
                        } catch (Exception exception) {
                            exception.printStackTrace();
                        }
                    }
                }
            }
        }
    }
}
