package io.github.opencubicchunks.cubicchunks.core.server;

import com.google.common.base.Predicate;
import gnu.trove.list.TShortList;
import gnu.trove.list.array.TShortArrayList;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.CubeUnWatchEvent;
import io.github.opencubicchunks.cubicchunks.api.world.ICubeProviderServer;
import io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.network.PacketCubeBlockChange;
import io.github.opencubicchunks.cubicchunks.core.network.PacketDispatcher;
import io.github.opencubicchunks.cubicchunks.core.network.PacketUnloadCube;
import io.github.opencubicchunks.cubicchunks.core.server.chunkio.async.forge.AsyncWorldIOExecutor;
import io.github.opencubicchunks.cubicchunks.core.util.AddressTools;
import io.github.opencubicchunks.cubicchunks.core.util.BucketSorterEntry;
import io.github.opencubicchunks.cubicchunks.core.util.ticket.ITicket;
import io.github.opencubicchunks.cubicchunks.core.world.cube.BlankCube;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeModContainer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/CubeWatcher.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class CubeWatcher implements ITicket, ICubeWatcher, BucketSorterEntry {
    private final CubeProviderServer cubeCache;
    private PlayerCubeMap playerCubeMap;

    @Nullable
    private Cube cube;
    private final CubePos cubePos;
    static final /* synthetic */ boolean $assertionsDisabled;
    private final ObjectArrayList<EntityPlayerMP> players = ObjectArrayList.wrap(new EntityPlayerMP[0]);
    private final ObjectArrayList<EntityPlayerMP> playersToAdd = ObjectArrayList.wrap(new EntityPlayerMP[1], 0);
    private final TShortList dirtyBlocks = new TShortArrayList(64);
    private long previousWorldTime = 0;
    private boolean sentToPlayers = false;
    private boolean loading = true;
    private boolean invalid = false;
    private long[] bucketDataEntry = null;
    private final Consumer<Cube> consumer = c -> {
        if (this.invalid) {
            return;
        }
        this.cube = c;
        this.loading = false;
        if (this.cube != null) {
            this.cube.getTickets().add(this);
        }
    };

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/server/CubeWatcher$SendToPlayersResult.class */
    public enum SendToPlayersResult {
        ALREADY_DONE,
        CUBE_SENT,
        WAITING
    }

    static {
        $assertionsDisabled = !CubeWatcher.class.desiredAssertionStatus();
    }

    CubeWatcher(PlayerCubeMap playerCubeMap, CubePos cubePos) {
        this.cubePos = cubePos;
        this.playerCubeMap = playerCubeMap;
        this.cubeCache = playerCubeMap.func_72688_a().getCubeCache();
        this.cubeCache.asyncGetCube(cubePos.getX(), cubePos.getY(), cubePos.getZ(), ICubeProviderServer.Requirement.LOAD, this.consumer);
    }

    void scheduleAddPlayer(EntityPlayerMP player) {
        if (!this.playersToAdd.contains(player)) {
            this.playersToAdd.add(player);
        }
    }

    void removeScheduledAddPlayer(EntityPlayerMP player) {
        this.playersToAdd.rem(player);
    }

    void addScheduledPlayers() {
        EntityPlayerMP player;
        if (!this.playersToAdd.isEmpty()) {
            EntityPlayerMP[] entityPlayerMPArr = (EntityPlayerMP[]) this.playersToAdd.elements();
            int length = entityPlayerMPArr.length;
            for (int i = 0; i < length && (player = entityPlayerMPArr[i]) != null; i++) {
                addPlayer(player);
            }
            this.playersToAdd.clear();
        }
    }

    void addPlayer(EntityPlayerMP player) {
        if (this.players.contains(player)) {
            CubicChunks.LOGGER.debug("Failed to add player. {} already is in cube at {}", player, this.cubePos);
            return;
        }
        if (this.players.isEmpty()) {
            this.previousWorldTime = getWorldTime();
        }
        this.players.add(player);
        if (this.sentToPlayers) {
            sendToPlayer(player);
            this.playerCubeMap.func_72688_a().func_73039_n().sendLeashedEntitiesInCube(player, getCube());
        }
    }

    void removePlayer(EntityPlayerMP player) {
        if (!this.players.contains(player)) {
            removeScheduledAddPlayer(player);
            if (this.players.isEmpty()) {
                this.playerCubeMap.removeEntry(this);
                return;
            }
            return;
        }
        if (this.cube == null) {
            this.players.remove(player);
            if (this.players.isEmpty()) {
                this.playerCubeMap.removeEntry(this);
                return;
            }
            return;
        }
        if (this.sentToPlayers) {
            PacketDispatcher.sendTo(new PacketUnloadCube(this.cubePos), player);
            this.playerCubeMap.removeSchedulesSendCubeToPlayer(this.cube, player);
        }
        this.players.remove(player);
        MinecraftForge.EVENT_BUS.post(new CubeUnWatchEvent(this.cube, this.cubePos, this, player));
        if (this.players.isEmpty()) {
            this.playerCubeMap.removeEntry(this);
        }
    }

    void invalidate() {
        if (this.loading) {
            AsyncWorldIOExecutor.dropQueuedCubeLoad(this.playerCubeMap.func_72688_a(), this.cubePos.getX(), this.cubePos.getY(), this.cubePos.getZ(), c -> {
                this.cube = c;
            });
        }
        this.invalid = true;
        this.playersToAdd.clear();
    }

    boolean providePlayerCube(boolean canGenerate) {
        if (this.loading || isWaitingForColumn()) {
            return false;
        }
        if (this.cube != null && (!canGenerate || !isWaitingForCube())) {
            return true;
        }
        int cubeX = this.cubePos.getX();
        int cubeY = this.cubePos.getY();
        int cubeZ = this.cubePos.getZ();
        this.playerCubeMap.func_72688_a().field_72984_F.func_76320_a("getCube");
        if (canGenerate) {
            this.cube = this.cubeCache.getCube(cubeX, cubeY, cubeZ, ICubeProviderServer.Requirement.LIGHT);
            if (!$assertionsDisabled && this.cube == null) {
                throw new AssertionError();
            }
            if (this.cube instanceof BlankCube) {
                this.cube = null;
                return false;
            }
            if (!this.cube.isFullyPopulated()) {
                return false;
            }
        } else {
            this.cube = this.cubeCache.getCube(cubeX, cubeY, cubeZ, ICubeProviderServer.Requirement.LOAD);
        }
        if (this.cube != null) {
            this.cube.getTickets().add(this);
        }
        this.playerCubeMap.func_72688_a().field_72984_F.func_76318_c("light");
        this.playerCubeMap.func_72688_a().field_72984_F.func_76319_b();
        return this.cube != null;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher
    public boolean isSentToPlayers() {
        return this.sentToPlayers;
    }

    boolean isWaitingForCube() {
        return (this.cube != null && this.cube.isFullyPopulated() && this.cube.isInitialLightingDone() && this.cube.isSurfaceTracked()) ? false : true;
    }

    boolean isWaitingForColumn() {
        ColumnWatcher columnEntry = this.playerCubeMap.getColumnWatcher(this.cubePos.chunkPos());
        return columnEntry == null || !columnEntry.func_187274_e();
    }

    SendToPlayersResult sendToPlayers() {
        if (this.sentToPlayers) {
            return SendToPlayersResult.ALREADY_DONE;
        }
        if (isWaitingForCube()) {
            return SendToPlayersResult.WAITING;
        }
        if (isWaitingForColumn()) {
            return SendToPlayersResult.WAITING;
        }
        if (!this.playerCubeMap.getColumnWatcher(this.cubePos.chunkPos()).func_187274_e()) {
            return SendToPlayersResult.WAITING;
        }
        this.dirtyBlocks.clear();
        this.sentToPlayers = true;
        ObjectListIterator it = this.players.iterator();
        while (it.hasNext()) {
            EntityPlayerMP playerEntry = (EntityPlayerMP) it.next();
            sendToPlayer(playerEntry);
        }
        return SendToPlayersResult.CUBE_SENT;
    }

    private void sendToPlayer(EntityPlayerMP player) {
        if (!this.sentToPlayers) {
            return;
        }
        if (!$assertionsDisabled && this.cube == null) {
            throw new AssertionError();
        }
        this.playerCubeMap.scheduleSendCubeToPlayer(this.cube, player);
    }

    void updateInhabitedTime() {
        long now = getWorldTime();
        if (this.cube == null) {
            this.previousWorldTime = now;
            return;
        }
        long inhabitedTime = this.cube.getColumn().func_177416_w();
        this.cube.getColumn().func_177415_c(inhabitedTime + (now - this.previousWorldTime));
        this.previousWorldTime = now;
    }

    void blockChanged(int localX, int localY, int localZ) {
        if (this.dirtyBlocks.isEmpty()) {
            this.playerCubeMap.addToUpdateEntry(this);
        }
        this.dirtyBlocks.add((short) AddressTools.getLocalAddress(localX, localY, localZ));
    }

    void update() {
        if (!this.sentToPlayers) {
            return;
        }
        if (!$assertionsDisabled && this.cube == null) {
            throw new AssertionError();
        }
        if (this.dirtyBlocks.isEmpty()) {
            return;
        }
        World world = this.cube.getWorld();
        if (this.dirtyBlocks.size() >= ForgeModContainer.clumpingThreshold) {
            this.players.forEach(entry -> {
                this.playerCubeMap.scheduleSendCubeToPlayer(this.cube, entry);
            });
        } else {
            PacketCubeBlockChange packet = null;
            ObjectListIterator it = this.players.iterator();
            while (it.hasNext()) {
                EntityPlayerMP player = (EntityPlayerMP) it.next();
                if (this.playerCubeMap.vanillaNetworkHandler.hasCubicChunks(player)) {
                    if (packet == null) {
                        packet = new PacketCubeBlockChange(this.cube, this.dirtyBlocks);
                    }
                    PacketDispatcher.sendTo(packet, player);
                } else {
                    this.playerCubeMap.vanillaNetworkHandler.sendBlockChanges(this.dirtyBlocks, this.cube, player);
                }
            }
            this.dirtyBlocks.forEach(localAddress -> {
                BlockPos pos = this.cube.localAddressToBlockPos(localAddress);
                IBlockState state = this.cube.getBlockState(pos);
                if (state.func_177230_c().hasTileEntity(state)) {
                    sendBlockEntityToAllPlayers(world.func_175625_s(pos));
                    return true;
                }
                return true;
            });
        }
        this.dirtyBlocks.clear();
    }

    private void sendBlockEntityToAllPlayers(@Nullable TileEntity blockEntity) {
        SPacketUpdateTileEntity sPacketUpdateTileEntityFunc_189518_D_;
        if (blockEntity == null || (sPacketUpdateTileEntityFunc_189518_D_ = blockEntity.func_189518_D_()) == null) {
            return;
        }
        sendPacketToAllPlayers((Packet<?>) sPacketUpdateTileEntityFunc_189518_D_);
    }

    boolean containsPlayer(EntityPlayerMP player) {
        return this.players.contains(player);
    }

    boolean hasPlayerMatching(Predicate<EntityPlayerMP> predicate) {
        EntityPlayerMP e;
        EntityPlayerMP[] entityPlayerMPArr = (EntityPlayerMP[]) this.players.elements();
        int length = entityPlayerMPArr.length;
        for (int i = 0; i < length && (e = entityPlayerMPArr[i]) != null; i++) {
            if (predicate.apply(e)) {
                return true;
            }
        }
        return false;
    }

    boolean hasPlayerMatchingInRange(Predicate<EntityPlayerMP> predicate, int range) {
        EntityPlayerMP e;
        double d = range * range;
        double cx = this.cubePos.getXCenter();
        double cy = this.cubePos.getYCenter();
        double cz = this.cubePos.getZCenter();
        EntityPlayerMP[] entityPlayerMPArr = (EntityPlayerMP[]) this.players.elements();
        int length = entityPlayerMPArr.length;
        for (int i = 0; i < length && (e = entityPlayerMPArr[i]) != null; i++) {
            if (predicate.apply(e)) {
                double dist = cx - e.field_70165_t;
                double dist2 = dist * dist;
                if (dist2 > d) {
                    continue;
                } else {
                    double dy = cy - e.field_70163_u;
                    double dist3 = dist2 + (dy * dy);
                    if (dist3 > d) {
                        continue;
                    } else {
                        double dz = cz - e.field_70161_v;
                        if (dist3 + (dz * dz) <= d) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private double getDistanceSq(CubePos cubePos, Entity entity) {
        double blockX = cubePos.getXCenter();
        double blockY = cubePos.getYCenter();
        double blockZ = cubePos.getZCenter();
        double dx = blockX - entity.field_70165_t;
        double dy = blockY - entity.field_70163_u;
        double dz = blockZ - entity.field_70161_v;
        return (dx * dx) + (dy * dy) + (dz * dz);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher
    @Nullable
    public Cube getCube() {
        return this.cube;
    }

    double getClosestPlayerDistance() {
        Entity entity;
        double min = Double.MAX_VALUE;
        Entity[] entityArr = (EntityPlayerMP[]) this.players.elements();
        int length = entityArr.length;
        for (int i = 0; i < length && (entity = entityArr[i]) != null; i++) {
            double dist = getDistanceSq(this.cubePos, entity);
            if (dist < min) {
                min = dist;
            }
        }
        return min;
    }

    private long getWorldTime() {
        return this.playerCubeMap.func_72688_a().func_72820_D();
    }

    private void sendPacketToAllPlayers(Packet<?> packet) {
        ObjectListIterator it = this.players.iterator();
        while (it.hasNext()) {
            EntityPlayerMP entry = (EntityPlayerMP) it.next();
            entry.field_71135_a.func_147359_a(packet);
        }
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher
    public void sendPacketToAllPlayers(IMessage packet) {
        ObjectListIterator it = this.players.iterator();
        while (it.hasNext()) {
            EntityPlayerMP entry = (EntityPlayerMP) it.next();
            PacketDispatcher.sendTo(packet, entry);
        }
    }

    CubePos getCubePos() {
        return this.cubePos;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher, io.github.opencubicchunks.cubicchunks.api.util.XYZAddressable
    public int getX() {
        return this.cubePos.getX();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher, io.github.opencubicchunks.cubicchunks.api.util.XYZAddressable
    public int getY() {
        return this.cubePos.getY();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher, io.github.opencubicchunks.cubicchunks.api.util.XYZAddressable
    public int getZ() {
        return this.cubePos.getZ();
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.util.ticket.ITicket, io.github.opencubicchunks.cubicchunks.api.world.ICubeWatcher
    public boolean shouldTick() {
        return false;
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
