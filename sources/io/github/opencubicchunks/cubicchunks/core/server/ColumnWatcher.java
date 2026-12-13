package io.github.opencubicchunks.cubicchunks.core.server;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.util.XZAddressable;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.IPlayerChunkMapEntry;
import io.github.opencubicchunks.cubicchunks.core.network.PacketColumn;
import io.github.opencubicchunks.cubicchunks.core.network.PacketDispatcher;
import io.github.opencubicchunks.cubicchunks.core.network.PacketHeightMapUpdate;
import io.github.opencubicchunks.cubicchunks.core.network.PacketUnloadColumn;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge.AsyncWorldIOExecutor;
import io.github.opencubicchunks.cubicchunks.core.util.AddressTools;
import io.github.opencubicchunks.cubicchunks.core.util.BucketSorterEntry;
import java.util.BitSet;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.ChunkWatchEvent;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/ColumnWatcher.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class ColumnWatcher extends PlayerChunkMapEntry implements XZAddressable, BucketSorterEntry {

    @Nonnull
    private final PlayerCubeMap playerCubeMap;

    @Nonnull
    private final BitSet dirtyColumns;
    private long[] bucketDataEntry;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !ColumnWatcher.class.desiredAssertionStatus();
    }

    ColumnWatcher(PlayerCubeMap playerCubeMap, ChunkPos pos) {
        super(playerCubeMap, pos.field_77276_a, pos.field_77275_b);
        this.dirtyColumns = new BitSet(256);
        this.bucketDataEntry = null;
        this.playerCubeMap = playerCubeMap;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private IPlayerChunkMapEntry self() {
        return (IPlayerChunkMapEntry) this;
    }

    public boolean func_187268_a(boolean canGenerate) {
        if (self().isLoading()) {
            return false;
        }
        if (self().getChunk() != null) {
            return true;
        }
        if (canGenerate) {
            Chunk chunk = this.playerCubeMap.func_72688_a().func_72863_F().func_186025_d(self().getPos().field_77276_a, self().getPos().field_77275_b);
            if (chunk.func_76621_g()) {
                return false;
            }
            self().setChunk(chunk);
        } else {
            self().setChunk(this.playerCubeMap.func_72688_a().func_72863_F().func_186028_c(self().getPos().field_77276_a, self().getPos().field_77275_b));
        }
        return self().getChunk() != null;
    }

    public void func_187276_a(EntityPlayerMP player) {
        if (!$assertionsDisabled && func_187266_f() != null && func_187266_f() != this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ())) {
            throw new AssertionError();
        }
        if (self().getPlayerList().contains(player)) {
            CubicChunks.LOGGER.debug("Failed to expand player. {} already is in chunk {}, {}", player, Integer.valueOf(func_187264_a().field_77276_a), Integer.valueOf(func_187264_a().field_77275_b));
            return;
        }
        if (self().getPlayerList().isEmpty()) {
            self().setLastUpdateInhabitedTime(this.playerCubeMap.func_72688_a().func_82737_E());
        }
        self().getPlayerList().add(player);
        if (func_187274_e()) {
            if (this.playerCubeMap.vanillaNetworkHandler.hasCubicChunks(player)) {
                PacketColumn message = new PacketColumn(func_187266_f());
                PacketDispatcher.sendTo(message, player);
            } else {
                this.playerCubeMap.vanillaNetworkHandler.sendColumnLoadPacket(func_187266_f(), player);
            }
            MinecraftForge.EVENT_BUS.post(new ChunkWatchEvent.Watch(func_187266_f(), player));
        }
    }

    public void func_187277_b(EntityPlayerMP player) {
        if (!$assertionsDisabled && func_187266_f() != null && func_187266_f() != this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ())) {
            throw new AssertionError();
        }
        if (!self().getPlayerList().contains(player)) {
            return;
        }
        if (func_187266_f() == null) {
            self().getPlayerList().remove(player);
            if (self().getPlayerList().isEmpty()) {
                if (self().isLoading()) {
                    AsyncWorldIOExecutor.dropQueuedColumnLoad(this.playerCubeMap.func_72688_a(), func_187264_a().field_77276_a, func_187264_a().field_77275_b, c -> {
                        self().getLoadedRunnable().run();
                    });
                }
                this.playerCubeMap.removeEntry(this);
                return;
            }
            return;
        }
        if (func_187274_e()) {
            if (this.playerCubeMap.vanillaNetworkHandler.hasCubicChunks(player)) {
                PacketDispatcher.sendTo(new PacketUnloadColumn(func_187264_a()), player);
            } else {
                this.playerCubeMap.vanillaNetworkHandler.sendColumnUnloadPacket(func_187264_a(), player);
            }
        }
        self().getPlayerList().remove(player);
        MinecraftForge.EVENT_BUS.post(new ChunkWatchEvent.UnWatch(func_187266_f(), player));
        if (self().getPlayerList().isEmpty()) {
            this.playerCubeMap.removeEntry(this);
        }
    }

    public boolean func_187272_b() {
        if (func_187274_e()) {
            return true;
        }
        if (func_187266_f() == null) {
            return false;
        }
        if (!$assertionsDisabled && func_187266_f() != this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ())) {
            throw new AssertionError();
        }
        try {
            PacketColumn message = new PacketColumn(func_187266_f());
            for (EntityPlayerMP player : self().getPlayerList()) {
                if (this.playerCubeMap.vanillaNetworkHandler.hasCubicChunks(player)) {
                    PacketDispatcher.sendTo(message, player);
                } else {
                    this.playerCubeMap.vanillaNetworkHandler.sendColumnLoadPacket(func_187266_f(), player);
                }
            }
            self().setSentToPlayers(true);
            return true;
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }

    @Deprecated
    public void func_187278_c(EntityPlayerMP player) {
        if (!$assertionsDisabled && func_187266_f() != this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ())) {
            throw new AssertionError();
        }
    }

    @Deprecated
    public void func_187265_a(int x, int y, int z) {
        if (!$assertionsDisabled && func_187266_f() != this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ())) {
            throw new AssertionError();
        }
        CubeWatcher watcher = this.playerCubeMap.getCubeWatcher(CubePos.fromBlockCoords(x, y, z));
        if (watcher != null) {
            watcher.blockChanged(x, y, z);
        }
    }

    public void func_187280_d() {
        if (!func_187274_e()) {
            return;
        }
        if (!$assertionsDisabled && func_187266_f() != this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ())) {
            throw new AssertionError("Column watcher " + this + " at " + func_187264_a() + " contains column " + func_187266_f() + " but loaded column is " + this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ()));
        }
        if (this.dirtyColumns.isEmpty()) {
            return;
        }
        if (!$assertionsDisabled && func_187266_f() == null) {
            throw new AssertionError();
        }
        for (EntityPlayerMP player : self().getPlayerList()) {
            if (this.playerCubeMap.vanillaNetworkHandler.hasCubicChunks(player)) {
                PacketDispatcher.sendTo(new PacketHeightMapUpdate(this.dirtyColumns, func_187266_f()), player);
            }
        }
        this.dirtyColumns.clear();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.util.XZAddressable
    public int getX() {
        return func_187264_a().field_77276_a;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.util.XZAddressable
    public int getZ() {
        return func_187264_a().field_77275_b;
    }

    void heightChanged(int localX, int localZ) {
        if (!func_187274_e()) {
            return;
        }
        if (!$assertionsDisabled && func_187266_f() != this.playerCubeMap.func_72688_a().func_72863_F().func_186026_b(getX(), getZ())) {
            throw new AssertionError();
        }
        if (this.dirtyColumns.isEmpty()) {
            this.playerCubeMap.addToUpdateEntry(this);
        }
        this.dirtyColumns.set(AddressTools.getLocalAddress(localX, localZ));
    }

    @Deprecated
    private List<EntityPlayerMP> getPlayers() {
        return self().getPlayerList();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.util.BucketSorterEntry
    public long[] getBucketEntryData() {
        return this.bucketDataEntry;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.util.BucketSorterEntry
    public void setBucketEntryData(long[] data) {
        this.bucketDataEntry = data;
    }
}
