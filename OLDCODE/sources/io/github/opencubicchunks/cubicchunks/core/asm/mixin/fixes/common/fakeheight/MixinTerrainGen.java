package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common.fakeheight;

import io.github.opencubicchunks.cubicchunks.core.util.CompatHandler;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.TerrainGen;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/fakeheight/MixinTerrainGen.class */
@Mixin({TerrainGen.class})
public class MixinTerrainGen {
    @Overwrite(remap = false)
    public static boolean decorate(World world, Random rand, ChunkPos chunkPos, DecorateBiomeEvent.Decorate.EventType type) {
        DecorateBiomeEvent.Decorate event = new DecorateBiomeEvent.Decorate(world, rand, chunkPos, (BlockPos) null, type);
        CompatHandler.postBiomeDecorateWithFakeWorldHeight(event);
        return event.getResult() != Event.Result.DENY;
    }
}
