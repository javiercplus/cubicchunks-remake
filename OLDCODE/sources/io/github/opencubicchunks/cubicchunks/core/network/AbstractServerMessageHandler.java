package io.github.opencubicchunks.cubicchunks.core.network;

import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/AbstractServerMessageHandler.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class AbstractServerMessageHandler<T extends IMessage> extends AbstractMessageHandler<T> {
    @Override // io.github.opencubicchunks.cubicchunks.core.network.AbstractMessageHandler
    public final void handleClientMessage(World world, EntityPlayer player, T message, MessageContext ctx) {
    }
}
