package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import com.google.common.collect.Multimap;
import com.google.common.collect.SetMultimap;
import java.util.Map;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/IForgeChunkManager.class */
@Mixin(value = {ForgeChunkManager.class}, remap = false)
public interface IForgeChunkManager {
    @Accessor
    static Map<World, Multimap<String, ForgeChunkManager.Ticket>> getTickets() {
        throw new Error("IForgeChunkManager failed to apply");
    }

    @Accessor
    static SetMultimap<String, ForgeChunkManager.Ticket> getPlayerTickets() {
        throw new Error("IForgeChunkManager failed to apply");
    }
}
