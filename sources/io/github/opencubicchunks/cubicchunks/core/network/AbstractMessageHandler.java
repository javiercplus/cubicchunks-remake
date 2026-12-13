package io.github.opencubicchunks.cubicchunks.core.network;

import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import io.github.opencubicchunks.cubicchunks.core.util.SideUtils;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IThreadListener;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/AbstractMessageHandler.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public abstract class AbstractMessageHandler<T extends IMessage> implements IMessageHandler<T, IMessage> {
    public abstract void handleClientMessage(World world, EntityPlayer entityPlayer, T t, MessageContext messageContext);

    public abstract void handleServerMessage(EntityPlayer entityPlayer, T t, MessageContext messageContext);

    @Nullable
    public final IMessage onMessage(T message, MessageContext ctx) {
        try {
            IThreadListener taskQueue = (IThreadListener) SideUtils.getForSide(() -> {
                return () -> {
                    return Minecraft.func_71410_x();
                };
            }, () -> {
                return () -> {
                    return FMLCommonHandler.instance().getMinecraftServerInstance();
                };
            });
            if (!taskQueue.func_152345_ab()) {
                taskQueue.func_152344_a(() -> {
                    onMessage(message, ctx);
                });
                return null;
            }
            World mainWorld = (World) SideUtils.getForSide(() -> {
                return ClientAccessProxy::getWorld;
            }, () -> {
                return () -> {
                    return FMLCommonHandler.instance().getMinecraftServerInstance().func_71218_a(0);
                };
            });
            if (mainWorld == null) {
                CubicChunks.LOGGER.warn("Received packet when world doesn't exist!");
                return null;
            }
            EntityPlayer player = (EntityPlayer) SideUtils.getForSide(ctx, () -> {
                return ClientAccessProxy::getPlayer;
            }, () -> {
                return c -> {
                    return c.getServerHandler().field_147369_b;
                };
            });
            if (ctx.side.isClient()) {
                handleClientMessage(mainWorld, player, message, ctx);
                return null;
            }
            handleServerMessage(player, message, ctx);
            return null;
        } catch (Throwable t) {
            CubicChunks.LOGGER.catching(t);
            FMLCommonHandler.instance().exitJava(-1, false);
            throw t;
        }
    }

    /* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/network/AbstractMessageHandler$ClientAccessProxy.class */
    private static class ClientAccessProxy {
        private ClientAccessProxy() {
        }

        static EntityPlayer getPlayer(MessageContext c) {
            return c.side.isClient() ? Minecraft.func_71410_x().field_71439_g : c.getServerHandler().field_147369_b;
        }

        @Nullable
        static World getWorld() {
            if (Minecraft.func_71410_x().func_147114_u() == null) {
                return null;
            }
            return Minecraft.func_71410_x().func_147114_u().getWorld();
        }
    }
}
