package com.methodology.tools.network;

import com.methodology.tools.MethodologyTools;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Asks the server to toggle the silk mode of the tool in the main hand. */
public record ToggleSilkModePayload() implements CustomPacketPayload {
    public static final ToggleSilkModePayload INSTANCE = new ToggleSilkModePayload();
    public static final Type<ToggleSilkModePayload> TYPE = new Type<>(MethodologyTools.id("toggle_silk_mode"));
    public static final StreamCodec<ByteBuf, ToggleSilkModePayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public Type<ToggleSilkModePayload> type() {
        return TYPE;
    }
}
