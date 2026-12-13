package io.github.opencubicchunks.cubicchunks.core.asm.optifine;

import net.minecraft.util.math.ChunkPos;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/optifine/ChunkPos3.class */
public class ChunkPos3 extends ChunkPos {
    private final int y;

    public ChunkPos3(int x, int y, int z) {
        super(x, z);
        this.y = y;
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ChunkPos3) || !super.equals(o)) {
            return false;
        }
        ChunkPos3 chunkPos3 = (ChunkPos3) o;
        if (this.field_77276_a != chunkPos3.field_77276_a || this.field_77275_b != chunkPos3.field_77275_b || this.y != chunkPos3.y) {
            return false;
        }
        return true;
    }

    public int hashCode() {
        int result = super.hashCode();
        return (31 * ((31 * ((31 * result) + this.field_77276_a)) + this.field_77275_b)) + this.y;
    }
}
