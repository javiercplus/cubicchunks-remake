package io.github.opencubicchunks.cubicchunks.world.level.cube.storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import io.github.opencubicchunks.cubicchunks.world.level.chunklike.CloPos;
import io.github.opencubicchunks.cubicchunks.world.level.cube.LevelCube;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.chunk.PalettedContainerFactory;

/**
 * Simple per-cube disk store: {@code cubes/<x>.<y>.<z>.nbt}, compressed NBT.
 * Region files can replace this later without changing CubeMap.
 */
public final class CubeRegionStorage {
    private final Path root;

    public CubeRegionStorage(Path root) {
        this.root = root;
    }

    public void save(LevelCube cube, HolderLookup.Provider provider) throws IOException {
        Files.createDirectories(this.root);
        NbtIo.writeCompressed(this.serialize(cube, provider), path(cube.getCloPos()));
    }

    /** Snapshot a cube to an in-memory tag on the caller's thread (cheap, no disk). */
    public CompoundTag serialize(LevelCube cube, HolderLookup.Provider provider) {
        return CubeSerializableData.copyOf(cube).write(provider);
    }

    /** Compress and write a pre-serialized tag to disk. Safe to call from an I/O thread. */
    public void writeTag(CompoundTag tag, CloPos pos) throws IOException {
        Files.createDirectories(this.root);
        NbtIo.writeCompressed(tag, path(pos));
    }

    public LevelCube load(CloPos pos, PalettedContainerFactory factory, HolderLookup.Provider provider) throws IOException {
        Path path = path(pos);
        if (!Files.exists(path)) {
            return null;
        }
        return CubeSerializableData.parse(NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap()), factory, provider);
    }

    public Path path(CloPos pos) {
        return this.root.resolve(pos.getX() + "." + pos.getY() + "." + pos.getZ() + ".nbt");
    }

    public Path root() {
        return this.root;
    }
}
