package com.methodology.tools.datagen;

import com.google.common.hash.Hashing;
import com.methodology.tools.MethodologyTools;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;

/** Writes the empty 9x9x9 structure that the GameTests run in. */
final class GameTestStructureProvider implements DataProvider {
    private static final int SIZE = 9;

    private final Path path;

    GameTestStructureProvider(PackOutput output) {
        this.path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(MethodologyTools.MOD_ID).resolve("structure").resolve("empty.nbt");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return CompletableFuture.runAsync(() -> {
            ListTag size = new ListTag();
            for (int axis = 0; axis < 3; axis++) {
                size.add(IntTag.valueOf(SIZE));
            }
            CompoundTag air = new CompoundTag();
            air.putString("Name", "minecraft:air");
            ListTag palette = new ListTag();
            palette.add(air);

            CompoundTag structure = new CompoundTag();
            structure.putInt("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
            structure.put("size", size);
            structure.put("palette", palette);
            structure.put("blocks", new ListTag());
            structure.put("entities", new ListTag());
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                NbtIo.writeCompressed(structure, bytes);
                output.writeIfNeeded(path, bytes.toByteArray(), Hashing.sha256().hashBytes(bytes.toByteArray()));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }, Util.backgroundExecutor());
    }

    @Override
    public String getName() {
        return "GameTest structures: " + MethodologyTools.MOD_ID;
    }
}
