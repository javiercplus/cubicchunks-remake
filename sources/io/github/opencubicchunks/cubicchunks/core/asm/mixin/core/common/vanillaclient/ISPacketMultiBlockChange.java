package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.vanillaclient;

import net.minecraft.network.play.server.SPacketMultiBlockChange;
import net.minecraft.util.math.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/vanillaclient/ISPacketMultiBlockChange.class */
@Mixin({SPacketMultiBlockChange.class})
public interface ISPacketMultiBlockChange {
    @Accessor
    void setChunkPos(ChunkPos chunkPos);

    @Accessor
    void setChangedBlocks(SPacketMultiBlockChange.BlockUpdateData[] blockUpdateDataArr);
}
