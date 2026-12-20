package com.methodology.tools.item;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** Whether a tool breaks one block or a 3x3 area. */
public enum MiningMode implements StringRepresentable {
    SINGLE("single"),
    AREA("area");

    public static final Codec<MiningMode> CODEC = StringRepresentable.fromEnum(MiningMode::values);
    public static final StreamCodec<ByteBuf, MiningMode> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(area -> area ? AREA : SINGLE, mode -> mode == AREA);

    private final String name;

    MiningMode(String name) {
        this.name = name;
    }

    public MiningMode next() {
        return this == SINGLE ? AREA : SINGLE;
    }

    public Component displayName() {
        return Component.translatable("mining_mode.methodology_tools." + name);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
