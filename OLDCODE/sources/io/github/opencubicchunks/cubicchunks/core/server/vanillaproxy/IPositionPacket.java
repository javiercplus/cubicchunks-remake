package io.github.opencubicchunks.cubicchunks.core.server.vanillaproxy;

import net.minecraft.util.math.BlockPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/vanillaproxy/IPositionPacket.class */
public interface IPositionPacket {
    void setPosOffset(BlockPos blockPos);

    boolean hasPosOffset();
}
