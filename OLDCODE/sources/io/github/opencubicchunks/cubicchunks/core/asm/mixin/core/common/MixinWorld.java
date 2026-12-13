package io.github.opencubicchunks.cubicchunks.core.asm.mixin.core.common;

import io.github.opencubicchunks.cubicchunks.api.util.Coords;
import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import io.github.opencubicchunks.cubicchunks.api.util.IntRange;
import io.github.opencubicchunks.cubicchunks.api.util.NotCubicChunksWorldException;
import io.github.opencubicchunks.cubicchunks.api.world.ICube;
import io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld;
import io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal;
import io.github.opencubicchunks.cubicchunks.core.lighting.LightingManager;
import io.github.opencubicchunks.cubicchunks.core.world.ICubeProviderInternal;
import io.github.opencubicchunks.cubicchunks.core.world.cube.Cube;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.profiler.Profiler;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.GameRules;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Implements;
import org.spongepowered.asm.mixin.Interface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/mixin/core/common/MixinWorld.class */
@MethodsReturnNonnullByDefault
@Mixin({World.class})
@ParametersAreNonnullByDefault
@Implements({@Interface(iface = ICubicWorld.class, prefix = "world$")})
public abstract class MixinWorld implements ICubicWorldInternal {

    @Shadow
    protected IChunkProvider field_73020_y;

    @Shadow
    @Mutable
    @Final
    public WorldProvider field_73011_w;

    @Shadow
    @Final
    public Random field_73012_v;

    @Shadow
    @Final
    public boolean field_72995_K;

    @Shadow
    @Final
    public Profiler field_72984_F;

    @Shadow
    @Mutable
    @Final
    protected ISaveHandler field_73019_z;

    @Shadow
    protected boolean field_72987_B;

    @Shadow
    protected WorldInfo field_72986_A;

    @Shadow
    protected int field_73005_l;

    @Nullable
    protected LightingManager lightingManager;
    protected boolean isCubicWorld;
    protected int minHeight = 0;
    protected int maxHeight = 256;
    protected int fakedMaxHeight = 0;
    private int minGenerationHeight = 0;
    private int maxGenerationHeight = 256;
    static final /* synthetic */ boolean $assertionsDisabled;

    @Shadow
    public abstract ISaveHandler func_72860_G();

    @Shadow
    public abstract boolean func_175707_a(BlockPos blockPos, BlockPos blockPos2);

    @Shadow
    public abstract boolean func_175697_a(BlockPos blockPos, int i);

    @Shadow
    protected abstract boolean func_175680_a(int i, int i2, boolean z);

    @Shadow
    public abstract boolean func_175701_a(BlockPos blockPos);

    @Shadow
    public abstract GameRules func_82736_K();

    @Shadow
    public abstract boolean func_72896_J();

    @Shadow
    public abstract boolean func_72911_I();

    @Shadow
    public abstract boolean func_175727_C(BlockPos blockPos);

    @Shadow
    public abstract DifficultyInstance func_175649_E(BlockPos blockPos);

    @Shadow
    public abstract BlockPos func_175725_q(BlockPos blockPos);

    @Shadow
    public abstract boolean func_175711_a(StructureBoundingBox structureBoundingBox);

    @Shadow
    public abstract boolean func_175662_w(BlockPos blockPos);

    @Shadow
    public abstract boolean func_175656_a(BlockPos blockPos, IBlockState iBlockState);

    @Shadow
    public abstract boolean func_175708_f(BlockPos blockPos, boolean z);

    @Shadow
    public abstract boolean func_175667_e(BlockPos blockPos);

    @Shadow
    public abstract Biome func_180494_b(BlockPos blockPos);

    @Shadow
    public abstract boolean func_175668_a(BlockPos blockPos, boolean z);

    @Shadow
    public abstract boolean func_189509_E(BlockPos blockPos);

    @Shadow
    public abstract Chunk func_175726_f(BlockPos blockPos);

    @Shadow
    public abstract boolean func_175678_i(BlockPos blockPos);

    @Shadow
    public abstract void func_175653_a(EnumSkyBlock enumSkyBlock, BlockPos blockPos, int i);

    @Shadow
    public abstract boolean func_72838_d(Entity entity);

    static {
        $assertionsDisabled = !MixinWorld.class.desiredAssertionStatus();
    }

    protected void initCubicWorld(IntRange heightRange, IntRange generationRange) {
        this.field_72986_A.setCubic(true);
        this.minHeight = heightRange.getMin();
        this.maxHeight = heightRange.getMax();
        this.fakedMaxHeight = this.maxHeight;
        this.minGenerationHeight = generationRange.getMin();
        this.maxGenerationHeight = generationRange.getMax();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public boolean isCubicWorld() {
        return this.isCubicWorld;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.IMinMaxHeight
    public int getMinHeight() {
        return this.minHeight;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.IMinMaxHeight
    public int getMaxHeight() {
        return this.maxHeight;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public int getMinGenerationHeight() {
        return this.minGenerationHeight;
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public int getMaxGenerationHeight() {
        return this.maxGenerationHeight;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public ICubeProviderInternal getCubeCache() {
        if (!isCubicWorld()) {
            throw new NotCubicChunksWorldException();
        }
        return this.field_73020_y;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal
    public LightingManager getLightingManager() {
        if (!isCubicWorld()) {
            throw new NotCubicChunksWorldException();
        }
        if ($assertionsDisabled || this.lightingManager != null) {
            return this.lightingManager;
        }
        throw new AssertionError();
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public boolean testForCubes(CubePos start, CubePos end, Predicate<? super ICube> cubeAllowed) {
        int minCubeX = start.getX();
        int minCubeY = start.getY();
        int minCubeZ = start.getZ();
        int maxCubeX = end.getX();
        int maxCubeY = end.getY();
        int maxCubeZ = end.getZ();
        for (int cubeX = minCubeX; cubeX <= maxCubeX; cubeX++) {
            for (int cubeY = minCubeY; cubeY <= maxCubeY; cubeY++) {
                for (int cubeZ = minCubeZ; cubeZ <= maxCubeZ; cubeZ++) {
                    Cube cube = getCubeCache().getLoadedCube(cubeX, cubeY, cubeZ);
                    if (!cubeAllowed.test(cube)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public Cube getCubeFromCubeCoords(int cubeX, int cubeY, int cubeZ) {
        return getCubeCache().getCube(cubeX, cubeY, cubeZ);
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal, io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public Cube getCubeFromBlockCoords(BlockPos pos) {
        return getCubeFromCubeCoords(Coords.blockToCube(pos.func_177958_n()), Coords.blockToCube(pos.func_177956_o()), Coords.blockToCube(pos.func_177952_p()));
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public int getEffectiveHeight(int blockX, int blockZ) {
        return this.field_73020_y.func_186025_d(Coords.blockToCube(blockX), Coords.blockToCube(blockZ)).func_76611_b(Coords.blockToLocal(blockX), Coords.blockToLocal(blockZ));
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal
    public void tickCubicWorld() {
        throw new NoSuchMethodError("World.tickCubicWorld: Classes extending World need to implement tickCubicWorld in CubicChunks");
    }

    @Override // io.github.opencubicchunks.cubicchunks.core.asm.mixin.ICubicWorldInternal
    public void fakeWorldHeight(int height) {
        this.fakedMaxHeight = height;
    }

    @Overwrite
    public int func_72800_K() {
        if (this.fakedMaxHeight != 0) {
            return this.fakedMaxHeight;
        }
        return this.field_73011_w.getHeight();
    }

    @Inject(method = {"checkLightFor"}, at = {@At("HEAD")}, cancellable = true)
    private void checkLightFor(EnumSkyBlock lightType, BlockPos pos, CallbackInfoReturnable<Boolean> ci) {
        if (!isCubicWorld()) {
            return;
        }
        ci.setReturnValue(Boolean.valueOf(getLightingManager().checkLightFor(lightType, pos)));
    }

    @Inject(method = {"markChunkDirty"}, at = {@At("HEAD")}, cancellable = true)
    private void onMarkChunkDirty(BlockPos pos, TileEntity unusedTileEntity, CallbackInfo ci) {
        if (isCubicWorld()) {
            Cube cube = getCubeCache().getLoadedCube(CubePos.fromBlockCoords(pos));
            if (cube != null) {
                cube.markDirty();
            }
            ci.cancel();
        }
    }

    @Overwrite
    public IBlockState func_180495_p(BlockPos pos) {
        if (func_189509_E(pos)) {
            return Blocks.field_150350_a.func_176223_P();
        }
        if (this.isCubicWorld) {
            ICube cube = this.field_73020_y.getCube(Coords.blockToCube(pos.func_177958_n()), Coords.blockToCube(pos.func_177956_o()), Coords.blockToCube(pos.func_177952_p()));
            return cube.getBlockState(pos);
        }
        Chunk chunk = func_175726_f(pos);
        return chunk.func_177435_g(pos);
    }

    @Inject(method = {"getTopSolidOrLiquidBlock"}, at = {@At("HEAD")}, cancellable = true)
    private void getTopSolidOrLiquidBlockCubicChunks(BlockPos pos, CallbackInfoReturnable<BlockPos> cir) {
        if (!isCubicWorld()) {
            return;
        }
        Chunk chunk = func_175726_f(pos);
        BlockPos currentPos = func_175725_q(pos);
        int minY = currentPos.func_177956_o() - 64;
        while (currentPos.func_177956_o() >= minY) {
            BlockPos nextPos = currentPos.func_177977_b();
            IBlockState state = chunk.func_177435_g(nextPos);
            if (state.func_185904_a().func_76230_c() && !state.func_177230_c().isLeaves(state, (IBlockAccess) this, nextPos) && !state.func_177230_c().isFoliage((IBlockAccess) this, nextPos)) {
                break;
            } else {
                currentPos = nextPos;
            }
        }
        cir.setReturnValue(currentPos);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public boolean isBlockColumnLoaded(BlockPos pos) {
        return isBlockColumnLoaded(pos, true);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.world.ICubicWorld
    public boolean isBlockColumnLoaded(BlockPos pos, boolean allowEmpty) {
        return func_175680_a(Coords.blockToCube(pos.func_177958_n()), Coords.blockToCube(pos.func_177952_p()), allowEmpty);
    }
}
