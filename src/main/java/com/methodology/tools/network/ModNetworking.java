package com.methodology.tools.network;

import com.methodology.tools.item.MiningMode;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.registry.ModDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";

    private ModNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar(PROTOCOL_VERSION)
                .playToServer(ToggleMiningModePayload.TYPE, ToggleMiningModePayload.STREAM_CODEC,
                        (payload, context) -> toggleMiningMode(context.player()))
                .playToServer(ToggleSilkModePayload.TYPE, ToggleSilkModePayload.STREAM_CODEC,
                        (payload, context) -> toggleSilkMode(context.player()));
    }

    /** Flips between single-block and 3x3 mining. Does nothing if the held item doesn't support it. */
    public static void toggleMiningMode(Player player) {
        ItemStack stack = player.getMainHandItem();
        if (player.isSpectator() || !(stack.getItem() instanceof ModularToolItem tool) || !tool.toolType().supportsAreaMining()) {
            return;
        }
        MiningMode mode = ModularToolItem.miningMode(stack).next();
        stack.set(ModDataComponents.MINING_MODE, mode);
        player.displayClientMessage(Component.translatable("message.methodology_tools.mining_mode", mode.displayName()), true);
    }

    /** Flips the built-in Silk Touch mode. Does nothing if the held item doesn't support it. */
    public static void toggleSilkMode(Player player) {
        ItemStack stack = player.getMainHandItem();
        if (player.isSpectator() || !(stack.getItem() instanceof ModularToolItem tool) || !tool.toolType().supportsSilkMode()) {
            return;
        }
        boolean silk = !stack.getOrDefault(ModDataComponents.SILK_MODE, false);
        stack.set(ModDataComponents.SILK_MODE, silk);
        player.displayClientMessage(Component.translatable("message.methodology_tools.silk_mode",
                Component.translatable(silk ? "silk_mode.methodology_tools.on" : "silk_mode.methodology_tools.off")), true);
    }
}
