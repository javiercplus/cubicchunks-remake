package io.github.opencubicchunks.cubicchunks.core.world.chunkloader;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.CubicChunksConfig;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.IForgeChunkManager;
import io.github.opencubicchunks.cubicchunks.core.server.PlayerCubeMap;
import io.github.opencubicchunks.cubicchunks.core.util.ReflectionUtil;
import io.github.opencubicchunks.cubicchunks.core.util.ticket.ITicket;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.lang.invoke.MethodHandle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLLog;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/world/chunkloader/CubicChunkManager.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
@Mod.EventBusSubscriber(modid = CubicChunks.MODID)
public class CubicChunkManager {
    private static final MethodHandle ticketConstructor = ReflectionUtil.constructHandle(ForgeChunkManager.Ticket.class, String.class, ForgeChunkManager.Type.class, World.class);

    public static void forceChunk(ForgeChunkManager.Ticket ticket, CubePos chunk) {
        if (ticket == null || chunk == null) {
            return;
        }
        if (ticket.getType() == ForgeChunkManager.Type.ENTITY && ticket.getEntity() == null) {
            throw new RuntimeException("Attempted to use an entity ticket to force a chunk, without an entity");
        }
        if (!ticket.isPlayerTicket() ? !IForgeChunkManager.getTickets().get(ticket.world).containsEntry(ticket.getModId(), ticket) : !IForgeChunkManager.getPlayerTickets().containsValue(ticket)) {
            FMLLog.log.fatal("The mod {} attempted to force load a chunk with an invalid ticket. This is not permitted.", ticket.getModId());
            return;
        }
        ((ICubicTicketInternal) ticket).addRequestedCube(chunk);
        Cube cube = (Cube) ticket.world.getCubeFromCubeCoords(chunk);
        cube.getTickets().add((ICubicTicketInternal) ticket);
        MinecraftForge.EVENT_BUS.post(new ForceCubeEvent(ticket, chunk));
        if (((ICubicTicketInternal) ticket).getMaxCubeDepth() > 0 && ((ICubicTicketInternal) ticket).requestedCubes().size() > ((ICubicTicketInternal) ticket).getMaxCubeDepth()) {
            CubePos removed = ((ICubicTicketInternal) ticket).requestedCubes().iterator().next();
            unforceChunk(ticket, removed);
        }
    }

    public static void reorderChunk(ForgeChunkManager.Ticket ticket, CubePos chunk) {
        if (ticket == null || chunk == null || !((ICubicTicketInternal) ticket).requestedCubes().contains(chunk)) {
            return;
        }
        ((ICubicTicketInternal) ticket).removeRequestedCube(chunk);
        ((ICubicTicketInternal) ticket).addRequestedCube(chunk);
    }

    public static void unforceChunk(ForgeChunkManager.Ticket ticket, CubePos chunk) {
        if (ticket == null || chunk == null) {
            return;
        }
        ((ICubicTicketInternal) ticket).removeRequestedCube(chunk);
        MinecraftForge.EVENT_BUS.post(new UnforceCubeEvent(ticket, chunk));
        Cube cube = (Cube) ticket.world.getCubeFromCubeCoords(chunk);
        cube.getTickets().remove((ICubicTicketInternal) ticket);
    }

    private static ModContainer getContainer(Object mod) {
        ModContainer container = (ModContainer) Loader.instance().getModObjectList().inverse().get(mod);
        return container;
    }

    public static ForgeChunkManager.Ticket makeTicket(String str, ForgeChunkManager.Type type, World world) {
        try {
            return (ForgeChunkManager.Ticket) ReflectionUtil.cast((Object) ticketConstructor.invoke(str, type, world));
        } catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }

    public static void onDeserializeTicket(NBTTagCompound ticketNBT, ForgeChunkManager.Ticket ticket) {
        NBTTagCompound cubicNBT = ticketNBT.func_74775_l(CubicChunks.MODID);
        if (cubicNBT == null) {
            return;
        }
        cubicNBT.func_74762_e("entityCubeY");
        Map<ChunkPos, IntSet> coordsMap = new HashMap<>();
        NBTTagList<NBTTagCompound> chunkMap = cubicNBT.func_150295_c("chunkMap", 10);
        for (NBTTagCompound entry : chunkMap) {
            int x = entry.func_74762_e("x");
            int z = entry.func_74762_e("z");
            coordsMap.put(new ChunkPos(x, z), new IntArraySet(entry.func_74759_k("cubes")));
        }
        ((ICubicTicketInternal) ticket).setAllForcedChunkCubes(coordsMap);
    }

    public static void onSerializeTicket(NBTTagCompound ticket, ForgeChunkManager.Ticket tick) {
        if (((ICubicTicketInternal) tick).getAllForcedChunkCubes().isEmpty()) {
            return;
        }
        NBTTagCompound cubicNBT = new NBTTagCompound();
        cubicNBT.func_74768_a("entityCubeY", ((ICubicTicketInternal) tick).getEntityChunkY());
        NBTTagList chunkMap = new NBTTagList();
        ((ICubicTicketInternal) tick).getAllForcedChunkCubes().forEach((pos, cubes) -> {
            NBTTagCompound entry = new NBTTagCompound();
            entry.func_74768_a("x", pos.field_77276_a);
            entry.func_74768_a("z", pos.field_77275_b);
            entry.func_74783_a("cubes", cubes.toIntArray());
            chunkMap.func_74742_a(entry);
        });
        cubicNBT.func_74782_a("chunkMap", chunkMap);
        ticket.func_74782_a(CubicChunks.MODID, cubicNBT);
    }

    public static void onLoadEntityTicketChunk(World world, ForgeChunkManager.Ticket tick) {
        if (((ICubicWorld) world).isCubicWorld()) {
            ICubicTicketInternal ticket = (ICubicTicketInternal) tick;
            ((ICubicWorld) world).getCubeFromCubeCoords(ticket.getEntityChunkX(), ticket.getEntityChunkY(), ticket.getEntityChunkZ());
        }
    }

    @SubscribeEvent
    public static void onForgeChunkManagerForceChunk(ForgeChunkManager.ForceChunkEvent event) {
        ForgeChunkManager.Ticket ticket = event.getTicket();
        WorldServer worldServer = ticket.world;
        if (!((ICubicWorld) worldServer).isCubicWorld() || !(worldServer instanceof WorldServer)) {
            return;
        }
        addForcedCubesHeuristic(event, ticket, worldServer);
    }

    private static void addForcedCubesHeuristic(ForgeChunkManager.ForceChunkEvent event, ForgeChunkManager.Ticket ticket, WorldServer worldInstance) {
        IntSet yCoords = ((ICubicTicketInternal) ticket).getAllForcedChunkCubes().get(event.getLocation());
        if (yCoords != null && !yCoords.isEmpty()) {
            yCoords.forEach(cubeY -> {
                ticket.world.getCubeFromCubeCoords(event.getLocation().field_77276_a, cubeY.intValue(), event.getLocation().field_77275_b).getTickets().add((ITicket) ticket);
            });
            return;
        }
        PlayerCubeMap cubeMap = (PlayerCubeMap) worldInstance.func_184164_w();
        PlayerChunkMapEntry columnWatcher = cubeMap.func_187301_b(event.getLocation().field_77276_a, event.getLocation().field_77275_b);
        if (columnWatcher == null) {
            ((ICubicTicketInternal) ticket).setForcedChunkCubes(event.getLocation(), new IntArraySet());
            return;
        }
        List<EntityPlayerMP> players = columnWatcher.getWatchingPlayers();
        int verticalViewDistance = CubicChunksConfig.verticalCubeLoadDistance;
        if (yCoords == null) {
            yCoords = new IntArraySet(players.size() * verticalViewDistance * 3);
        }
        for (EntityPlayerMP player : players) {
            for (int dy = -verticalViewDistance; dy <= verticalViewDistance; dy++) {
                int cubeY2 = Coords.getCubeYForEntity(player) + dy;
                Cube cube = (Cube) ((ICubicWorld) worldInstance).getCubeFromCubeCoords(event.getLocation().field_77276_a, cubeY2, event.getLocation().field_77275_b);
                cube.getTickets().add((ITicket) ticket);
                yCoords.add(cubeY2);
            }
        }
        ((ICubicTicketInternal) ticket).setForcedChunkCubes(event.getLocation(), yCoords);
    }

    @SubscribeEvent
    public static void onForgeChunkManagerUnforceChunk(ForgeChunkManager.UnforceChunkEvent event) {
        ICubicTicketInternal ticket = event.getTicket();
        ICubicWorld iCubicWorld = ((ForgeChunkManager.Ticket) ticket).world;
        if (!iCubicWorld.isCubicWorld()) {
            return;
        }
        IntSet forcedCubes = ticket.getAllForcedChunkCubes().get(event.getLocation());
        if (forcedCubes == null) {
            CubicChunks.LOGGER.warn("CubicChunkManager: Unforcing chunk with no information about forced cubes at " + event.getLocation());
            return;
        }
        IntIterator it = forcedCubes.iterator();
        while (it.hasNext()) {
            int cubeY = ((Integer) it.next()).intValue();
            Cube cube = (Cube) iCubicWorld.getCubeFromCubeCoords(event.getLocation().field_77276_a, cubeY, event.getLocation().field_77275_b);
            cube.getTickets().remove(ticket);
        }
        ticket.clearForcedChunkCubes(event.getLocation());
    }

    public static int getCubeDepthFor(String modId) {
        return CubicChunksConfig.modMaxCubesPerChunkloadingTicket.getOrDefault(modId, Integer.valueOf(CubicChunksConfig.defaultMaxCubesPerChunkloadingTicket)).intValue();
    }
}
