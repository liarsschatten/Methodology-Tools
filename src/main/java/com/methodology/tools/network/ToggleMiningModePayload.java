package com.methodology.tools.network;

import com.methodology.tools.MethodologyTools;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Asks the server to toggle the mining mode of the tool in the main hand. */
public record ToggleMiningModePayload() implements CustomPacketPayload {
    public static final ToggleMiningModePayload INSTANCE = new ToggleMiningModePayload();
    public static final Type<ToggleMiningModePayload> TYPE = new Type<>(MethodologyTools.id("toggle_mining_mode"));
    public static final StreamCodec<ByteBuf, ToggleMiningModePayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<ToggleMiningModePayload> type() {
        return TYPE;
    }
}
