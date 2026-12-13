package io.github.opencubicchunks.cubicchunks.core.asm.mixin.noncritical.common.command;

import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.worldgen.generator.GlobalGeneratorConfig;
import java.lang.ref.WeakReference;
import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/noncritical/common/command/MixinCommandBase.class */
@MethodsReturnNonnullByDefault
@Mixin({CommandBase.class})
@ParametersAreNonnullByDefault
public class MixinCommandBase {

    @Nonnull
    private static WeakReference<ICubicWorld> commandWorld = new WeakReference<>(null);

    @Inject(method = {"parseBlockPos"}, at = {@At("HEAD")})
    private static void parseBlockPosPre(ICommandSender sender, String[] args, int startIndex, boolean centerBlock, CallbackInfoReturnable<?> cbi) {
        commandWorld = new WeakReference<>(sender.func_130014_f_());
    }

    @ModifyArg(method = {"parseBlockPos"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/command/CommandBase;parseDouble(DLjava/lang/String;IIZ)D", ordinal = 1), index = 2)
    private static int getMinY(int original) {
        ICubicWorld world = commandWorld.get();
        if (world == null) {
            return original;
        }
        return world.getMinHeight();
    }

    @ModifyArg(method = {"parseBlockPos"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/command/CommandBase;parseDouble(DLjava/lang/String;IIZ)D", ordinal = 1), index = GlobalGeneratorConfig.Y_SECTIONS)
    private static int getMaxY(int original) {
        ICubicWorld world = commandWorld.get();
        if (world == null) {
            return original;
        }
        return world.getMaxHeight();
    }
}
