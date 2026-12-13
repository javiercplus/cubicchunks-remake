package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common.forge;

import com.google.common.cache.CacheBuilder;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.ListMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.SetMultimap;
import com.google.common.collect.UnmodifiableIterator;
import io.github.opencubicchunks.cubicchunks.core.world.chunkloader.CubicChunkManager;
import io.github.opencubicchunks.cubicchunks.core.world.chunkloader.ICubicTicketInternal;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.fml.common.FMLLog;
import net.minecraftforge.fml.common.Loader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/forge/MixinForgeChunkManager.class */
@Mixin({ForgeChunkManager.class})
public abstract class MixinForgeChunkManager {

    @Shadow(remap = false)
    private static Map<World, Multimap<String, ForgeChunkManager.Ticket>> tickets;

    @Shadow(remap = false)
    private static Map<World, ImmutableSetMultimap<ChunkPos, ForgeChunkManager.Ticket>> forcedChunks;

    @Shadow(remap = false)
    private static Map<String, ForgeChunkManager.LoadingCallback> callbacks;

    @Shadow(remap = false)
    private static BiMap<UUID, ForgeChunkManager.Ticket> pendingEntities;

    @Shadow(remap = false)
    private static int dormantChunkCacheSize;

    @Shadow(remap = false)
    private static Map<Object, Object> dormantChunkCache;

    @Shadow(remap = false)
    private static SetMultimap<String, ForgeChunkManager.Ticket> playerTickets;

    @Shadow(remap = false)
    public static int getMaxTicketLengthFor(String modId) {
        throw new Error("WTF!?");
    }

    @Overwrite(remap = false)
    static void loadWorld(World world) {
        tickets.put(world, ArrayListMultimap.create());
        forcedChunks.put(world, ImmutableSetMultimap.of());
        if (!(world instanceof WorldServer)) {
            return;
        }
        if (dormantChunkCacheSize != 0) {
            dormantChunkCache.put(world, CacheBuilder.newBuilder().maximumSize(dormantChunkCacheSize).build());
        }
        WorldServer worldServer = (WorldServer) world;
        File chunkDir = worldServer.getChunkSaveLocation();
        File chunkLoaderData = new File(chunkDir, "forcedchunks.dat");
        if (chunkLoaderData.exists() && chunkLoaderData.isFile()) {
            ArrayListMultimap<String, ForgeChunkManager.Ticket> loadedTickets = ArrayListMultimap.create();
            Map<String, ListMultimap<String, ForgeChunkManager.Ticket>> playerLoadedTickets = Maps.newHashMap();
            try {
                NBTTagCompound forcedChunkData = CompressedStreamTools.func_74797_a(chunkLoaderData);
                NBTTagList ticketList = forcedChunkData.func_150295_c("TicketList", 10);
                for (int i = 0; i < ticketList.func_74745_c(); i++) {
                    NBTTagCompound ticketHolder = ticketList.func_150305_b(i);
                    String modId = ticketHolder.func_74779_i("Owner");
                    boolean isPlayer = "forge".equals(modId);
                    if (!isPlayer && !Loader.isModLoaded(modId)) {
                        FMLLog.log.warn("Found chunkloading data for mod {} which is currently not available or active - it will be removed from the world save", modId);
                    } else if (!isPlayer && !callbacks.containsKey(modId)) {
                        FMLLog.log.warn("The mod {} has registered persistent chunkloading data but doesn't seem to want to be called back with it - it will be removed from the world save", modId);
                    } else {
                        NBTTagList tickets2 = ticketHolder.func_150295_c("Tickets", 10);
                        for (int j = 0; j < tickets2.func_74745_c(); j++) {
                            NBTTagCompound ticket = tickets2.func_150305_b(j);
                            modId = ticket.func_74764_b("ModId") ? ticket.func_74779_i("ModId") : modId;
                            ForgeChunkManager.Type type = ForgeChunkManager.Type.values()[ticket.func_74771_c("Type")];
                            ICubicTicketInternal iCubicTicketInternalMakeTicket = CubicChunkManager.makeTicket(modId, type, world);
                            CubicChunkManager.onDeserializeTicket(ticket, iCubicTicketInternalMakeTicket);
                            if (ticket.func_74764_b("ModData")) {
                                iCubicTicketInternalMakeTicket.setModData(ticket.func_74775_l("ModData"));
                            }
                            if (ticket.func_74764_b("Player")) {
                                iCubicTicketInternalMakeTicket.setPlayer(ticket.func_74779_i("Player"));
                                if (!playerLoadedTickets.containsKey(iCubicTicketInternalMakeTicket.getModId())) {
                                    playerLoadedTickets.put(modId, ArrayListMultimap.create());
                                }
                                playerLoadedTickets.get(iCubicTicketInternalMakeTicket.getModId()).put(iCubicTicketInternalMakeTicket.getPlayerName(), iCubicTicketInternalMakeTicket);
                            } else {
                                loadedTickets.put(modId, iCubicTicketInternalMakeTicket);
                            }
                            if (type == ForgeChunkManager.Type.ENTITY) {
                                iCubicTicketInternalMakeTicket.setEntityChunkX(ticket.func_74762_e("chunkX"));
                                iCubicTicketInternalMakeTicket.setEntityChunkZ(ticket.func_74762_e("chunkZ"));
                                UUID uuid = new UUID(ticket.func_74763_f("PersistentIDMSB"), ticket.func_74763_f("PersistentIDLSB"));
                                pendingEntities.put(uuid, iCubicTicketInternalMakeTicket);
                            }
                        }
                    }
                }
                UnmodifiableIterator it = ImmutableSet.copyOf(pendingEntities.values()).iterator();
                while (it.hasNext()) {
                    ICubicTicketInternal iCubicTicketInternal = (ForgeChunkManager.Ticket) it.next();
                    if (iCubicTicketInternal.getType() == ForgeChunkManager.Type.ENTITY && iCubicTicketInternal.getEntity() == null) {
                        world.func_72964_e(iCubicTicketInternal.getEntityChunkX(), iCubicTicketInternal.getEntityChunkZ());
                        CubicChunkManager.onLoadEntityTicketChunk(world, iCubicTicketInternal);
                    }
                }
                UnmodifiableIterator it2 = ImmutableSet.copyOf(pendingEntities.values()).iterator();
                while (it2.hasNext()) {
                    ForgeChunkManager.Ticket tick = (ForgeChunkManager.Ticket) it2.next();
                    if (tick.getType() == ForgeChunkManager.Type.ENTITY && tick.getEntity() == null) {
                        FMLLog.log.warn("Failed to load persistent chunkloading entity {} from store.", pendingEntities.inverse().get(tick));
                        loadedTickets.remove(tick.getModId(), tick);
                    }
                }
                pendingEntities.clear();
                for (String modId2 : loadedTickets.keySet()) {
                    ForgeChunkManager.OrderedLoadingCallback orderedLoadingCallback = (ForgeChunkManager.LoadingCallback) callbacks.get(modId2);
                    if (orderedLoadingCallback != null) {
                        int maxTicketLength = getMaxTicketLengthFor(modId2);
                        List<ForgeChunkManager.Ticket> tickets3 = loadedTickets.get(modId2);
                        if (orderedLoadingCallback instanceof ForgeChunkManager.OrderedLoadingCallback) {
                            ForgeChunkManager.OrderedLoadingCallback orderedLoadingCallback2 = orderedLoadingCallback;
                            tickets3 = orderedLoadingCallback2.ticketsLoaded(ImmutableList.copyOf(tickets3), world, maxTicketLength);
                        }
                        if (tickets3.size() > maxTicketLength) {
                            FMLLog.log.warn("The mod {} has too many open chunkloading tickets {}. Excess will be dropped", modId2, Integer.valueOf(tickets3.size()));
                            tickets3.subList(maxTicketLength, tickets3.size()).clear();
                        }
                        tickets.get(world).putAll(modId2, tickets3);
                        orderedLoadingCallback.ticketsLoaded(ImmutableList.copyOf(tickets3), world);
                    }
                }
                for (String modId3 : playerLoadedTickets.keySet()) {
                    ForgeChunkManager.PlayerOrderedLoadingCallback playerOrderedLoadingCallback = (ForgeChunkManager.LoadingCallback) callbacks.get(modId3);
                    if (playerOrderedLoadingCallback != null) {
                        Multimap multimapPlayerTicketsLoaded = (ListMultimap) playerLoadedTickets.get(modId3);
                        if (playerOrderedLoadingCallback instanceof ForgeChunkManager.PlayerOrderedLoadingCallback) {
                            ForgeChunkManager.PlayerOrderedLoadingCallback orderedLoadingCallback3 = playerOrderedLoadingCallback;
                            multimapPlayerTicketsLoaded = orderedLoadingCallback3.playerTicketsLoaded(ImmutableListMultimap.copyOf(multimapPlayerTicketsLoaded), world);
                            playerTickets.putAll(multimapPlayerTicketsLoaded);
                        }
                        tickets.get(world).putAll("forge", multimapPlayerTicketsLoaded.values());
                        playerOrderedLoadingCallback.ticketsLoaded(ImmutableList.copyOf(multimapPlayerTicketsLoaded.values()), world);
                    }
                }
            } catch (IOException e) {
                FMLLog.log.warn("Unable to read forced chunk data at {} - it will be ignored", chunkLoaderData.getAbsolutePath(), e);
            }
        }
    }

    @Inject(method = {"saveWorld"}, at = {@At(value = "CONSTANT", args = {"stringValue=ChunkListDepth"})}, locals = LocalCapture.CAPTURE_FAILHARD, remap = false)
    private static void onSaveTicket(World world, CallbackInfo ci, WorldServer worldServer, File chunkDir, File chunkLoaderData, NBTTagCompound forcedChunkData, NBTTagList ticketList, Multimap<String, ForgeChunkManager.Ticket> ticketSet, Iterator<String> var7, String modId, NBTTagCompound ticketHolder, NBTTagList tickets2, Iterator<ForgeChunkManager.Ticket> var11, ForgeChunkManager.Ticket tick, NBTTagCompound ticket) {
        CubicChunkManager.onSerializeTicket(ticket, tick);
    }
}
