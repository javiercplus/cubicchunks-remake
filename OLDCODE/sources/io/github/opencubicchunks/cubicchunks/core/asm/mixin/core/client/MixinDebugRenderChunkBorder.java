package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.debug.DebugRendererChunkBorder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/client/MixinDebugRenderChunkBorder.class */
@Mixin({DebugRendererChunkBorder.class})
public class MixinDebugRenderChunkBorder {
    private boolean isCubicWorld() {
        return Minecraft.func_71410_x().field_71441_e.isCubicWorld();
    }

    @Inject(method = {"render"}, at = {@At("HEAD")}, cancellable = true)
    private void renderChunkBorder(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (!isCubicWorld()) {
            return;
        }
        ci.cancel();
        EntityPlayerSP entityPlayerSP = Minecraft.func_71410_x().field_71439_g;
        Tessellator tessellator = Tessellator.func_178181_a();
        BufferBuilder bufferbuilder = tessellator.func_178180_c();
        double playerX = ((EntityPlayer) entityPlayerSP).field_70142_S + ((((EntityPlayer) entityPlayerSP).field_70165_t - ((EntityPlayer) entityPlayerSP).field_70142_S) * ((double) partialTicks));
        double playerY = ((EntityPlayer) entityPlayerSP).field_70137_T + ((((EntityPlayer) entityPlayerSP).field_70163_u - ((EntityPlayer) entityPlayerSP).field_70137_T) * ((double) partialTicks));
        double playerZ = ((EntityPlayer) entityPlayerSP).field_70136_U + ((((EntityPlayer) entityPlayerSP).field_70161_v - ((EntityPlayer) entityPlayerSP).field_70136_U) * ((double) partialTicks));
        double yOffset = (Math.round(playerY / 16.0d) * 16) - 128;
        double minY = (0.0d - playerY) + yOffset;
        double maxY = (256.0d - playerY) + yOffset;
        GlStateManager.func_179090_x();
        GlStateManager.func_179084_k();
        double chunkX = ((double) (((EntityPlayer) entityPlayerSP).field_70176_ah << 4)) - playerX;
        double chunkZ = ((double) (((EntityPlayer) entityPlayerSP).field_70164_aj << 4)) - playerZ;
        GlStateManager.func_187441_d(1.0f);
        bufferbuilder.func_181668_a(3, DefaultVertexFormats.field_181706_f);
        for (int i = -16; i <= 32; i += 16) {
            for (int j = -16; j <= 32; j += 16) {
                bufferbuilder.func_181662_b(chunkX + ((double) i), minY, chunkZ + ((double) j)).func_181666_a(1.0f, 0.0f, 0.0f, 0.0f).func_181675_d();
                bufferbuilder.func_181662_b(chunkX + ((double) i), minY, chunkZ + ((double) j)).func_181666_a(1.0f, 0.0f, 0.0f, 0.5f).func_181675_d();
                bufferbuilder.func_181662_b(chunkX + ((double) i), maxY, chunkZ + ((double) j)).func_181666_a(1.0f, 0.0f, 0.0f, 0.5f).func_181675_d();
                bufferbuilder.func_181662_b(chunkX + ((double) i), maxY, chunkZ + ((double) j)).func_181666_a(1.0f, 0.0f, 0.0f, 0.0f).func_181675_d();
            }
        }
        for (int k = 2; k < 16; k += 2) {
            bufferbuilder.func_181662_b(chunkX + ((double) k), minY, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + ((double) k), minY, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + ((double) k), maxY, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + ((double) k), maxY, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + ((double) k), minY, chunkZ + 16.0d).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + ((double) k), minY, chunkZ + 16.0d).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + ((double) k), maxY, chunkZ + 16.0d).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + ((double) k), maxY, chunkZ + 16.0d).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
        }
        for (int l = 2; l < 16; l += 2) {
            bufferbuilder.func_181662_b(chunkX, minY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, minY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, maxY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, maxY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, minY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, minY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, maxY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, maxY, chunkZ + ((double) l)).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
        }
        for (int i1 = (int) yOffset; i1 <= 256 + ((int) yOffset); i1 += 2) {
            double d7 = ((double) i1) - playerY;
            bufferbuilder.func_181662_b(chunkX, d7, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d7, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d7, chunkZ + 16.0d).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, d7, chunkZ + 16.0d).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, d7, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d7, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d7, chunkZ).func_181666_a(1.0f, 1.0f, 0.0f, 0.0f).func_181675_d();
        }
        tessellator.func_78381_a();
        GlStateManager.func_187441_d(2.0f);
        bufferbuilder.func_181668_a(3, DefaultVertexFormats.field_181706_f);
        for (int j1 = 0; j1 <= 16; j1 += 16) {
            for (int l1 = 0; l1 <= 16; l1 += 16) {
                bufferbuilder.func_181662_b(chunkX + ((double) j1), minY, chunkZ + ((double) l1)).func_181666_a(0.25f, 0.25f, 1.0f, 0.0f).func_181675_d();
                bufferbuilder.func_181662_b(chunkX + ((double) j1), minY, chunkZ + ((double) l1)).func_181666_a(0.25f, 0.25f, 1.0f, 1.0f).func_181675_d();
                bufferbuilder.func_181662_b(chunkX + ((double) j1), maxY, chunkZ + ((double) l1)).func_181666_a(0.25f, 0.25f, 1.0f, 1.0f).func_181675_d();
                bufferbuilder.func_181662_b(chunkX + ((double) j1), maxY, chunkZ + ((double) l1)).func_181666_a(0.25f, 0.25f, 1.0f, 0.0f).func_181675_d();
            }
        }
        for (int k1 = (int) yOffset; k1 <= 256 + ((int) yOffset); k1 += 16) {
            double d8 = ((double) k1) - playerY;
            bufferbuilder.func_181662_b(chunkX, d8, chunkZ).func_181666_a(0.25f, 0.25f, 1.0f, 0.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d8, chunkZ).func_181666_a(0.25f, 0.25f, 1.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d8, chunkZ + 16.0d).func_181666_a(0.25f, 0.25f, 1.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, d8, chunkZ + 16.0d).func_181666_a(0.25f, 0.25f, 1.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX + 16.0d, d8, chunkZ).func_181666_a(0.25f, 0.25f, 1.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d8, chunkZ).func_181666_a(0.25f, 0.25f, 1.0f, 1.0f).func_181675_d();
            bufferbuilder.func_181662_b(chunkX, d8, chunkZ).func_181666_a(0.25f, 0.25f, 1.0f, 0.0f).func_181675_d();
        }
        tessellator.func_78381_a();
        GlStateManager.func_187441_d(1.0f);
        GlStateManager.func_179147_l();
        GlStateManager.func_179098_w();
    }
}
