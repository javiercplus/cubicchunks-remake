package io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge;

import com.google.common.base.MoreObjects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/chunkio/async/forge/QueuedCube.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
class QueuedCube {
    final int x;
    final int y;
    final int z;

    @Nonnull
    final World world;

    QueuedCube(int x, int y, int z, World world) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.world = world;
    }

    public int hashCode() {
        return ((this.x * 31) + (((this.y * 23) * this.z) * 29)) ^ this.world.hashCode();
    }

    public boolean equals(@Nullable Object object) {
        if (object == null) {
            return false;
        }
        if (object == this) {
            return true;
        }
        if (object instanceof QueuedCube) {
            QueuedCube other = (QueuedCube) object;
            return this.x == other.x && this.y == other.y && this.z == other.z && this.world == other.world;
        }
        return false;
    }

    public String toString() {
        return MoreObjects.toStringHelper(this).addValue(this.world).add("x", this.x).add("y", this.y).add("z", this.z).toString();
    }
}
