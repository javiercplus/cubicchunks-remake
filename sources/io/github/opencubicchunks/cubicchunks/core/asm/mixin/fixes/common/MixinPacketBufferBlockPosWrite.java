package io.github.opencubicchunks.cubicchunks.core.asm.mixin.fixes.common;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/fixes/common/MixinPacketBufferBlockPosWrite.class */
@Mixin({PacketBuffer.class})
public abstract class MixinPacketBufferBlockPosWrite {
    @Shadow
    public abstract long readLong();

    @Shadow
    public abstract ByteBuf writeLong(long j);

    @Shadow
    public abstract int func_150792_a();

    @Shadow
    public abstract PacketBuffer func_150787_b(int i);

    @Overwrite
    public BlockPos func_179259_c() {
        long data = readLong();
        BlockPos pos = BlockPos.func_177969_a(data);
        if (pos.func_177956_o() == -2048) {
            return new BlockPos(pos.func_177958_n(), func_150792_a(), pos.func_177952_p());
        }
        return pos;
    }

    @Overwrite
    public PacketBuffer func_179255_a(BlockPos pos) {
        int y = pos.func_177956_o();
        if (y <= 2047 && y >= -2047) {
            writeLong(pos.func_177986_g());
        } else {
            writeLong(new BlockPos(pos.func_177958_n(), -2048, pos.func_177952_p()).func_177986_g());
            func_150787_b(y);
        }
        return (PacketBuffer) this;
    }
}
