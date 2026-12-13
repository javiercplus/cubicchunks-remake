package io.github.opencubicchunks.cubicchunks.api.worldgen.populator;

import io.github.opencubicchunks.cubicchunks.api.util.CubePos;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/api/worldgen/populator/CubicPopulatorList.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public final class CubicPopulatorList implements ICubicPopulator {
    private List<ICubicPopulator> list;

    public CubicPopulatorList(List<ICubicPopulator> populators) {
        this();
        this.list.addAll(populators);
    }

    public CubicPopulatorList() {
        this.list = new ArrayList();
    }

    public void add(ICubicPopulator populator) {
        this.list.add(populator);
    }

    public void makeImmutable() {
        this.list = Collections.unmodifiableList(this.list);
    }

    @Override // io.github.opencubicchunks.cubicchunks.api.worldgen.populator.ICubicPopulator
    public void generate(World world, Random random, CubePos pos, Biome biome) {
        this.list.forEach(p -> {
            p.generate(world, random, pos, biome);
        });
    }
}
