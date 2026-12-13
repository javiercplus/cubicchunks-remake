package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.server.CubicAnvilChunkLoader;
import io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal;
import io.github.opencubicchunks.cubicchunks.core.world.provider.ICubicWorldProvider;
import java.io.File;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.chunk.storage.AnvilSaveHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinAnvilSaveHandler.class */
@Mixin({AnvilSaveHandler.class})
public class MixinAnvilSaveHandler {
    @Redirect(method = {"getChunkLoader"}, at = @At(value = "NEW", target = "net/minecraft/world/chunk/storage/AnvilChunkLoader"))
    private AnvilChunkLoader getChunkLoader(File file, DataFixer dataFixer, WorldProvider provider) {
        ICubicWorld world = ((ICubicWorldProvider) provider).getWorld();
        if (world.isCubicWorld()) {
            return new CubicAnvilChunkLoader(file, dataFixer, () -> {
                return ((ICubeProviderInternal.Server) world.getCubeCache()).getCubeIO();
            });
        }
        return new AnvilChunkLoader(file, dataFixer);
    }
}
