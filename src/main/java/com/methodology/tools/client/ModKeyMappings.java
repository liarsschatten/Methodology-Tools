package com.methodology.tools.client;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.network.ToggleMiningModePayload;
import com.methodology.tools.network.ToggleSilkModePayload;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = MethodologyTools.MOD_ID, value = Dist.CLIENT)
public final class ModKeyMappings {
    public static final String CATEGORY = "key.categories.methodology_tools";
    public static final KeyMapping TOGGLE_MINING_MODE = key("toggle_mining_mode", GLFW.GLFW_KEY_V);
    public static final KeyMapping TOGGLE_SILK_MODE = key("toggle_silk_mode", GLFW.GLFW_KEY_B);

    private ModKeyMappings() {}

    static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_MINING_MODE);
        event.register(TOGGLE_SILK_MODE);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        handle(TOGGLE_MINING_MODE, ToolType::supportsAreaMining, ToggleMiningModePayload.INSTANCE);
        handle(TOGGLE_SILK_MODE, ToolType::supportsSilkMode, ToggleSilkModePayload.INSTANCE);
    }

    private static void handle(KeyMapping key, Predicate<ToolType> supported, CustomPacketPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        while (key.consumeClick()) {
            if (minecraft.player != null && minecraft.player.getMainHandItem().getItem() instanceof ModularToolItem tool
                    && supported.test(tool.toolType())) {
                PacketDistributor.sendToServer(payload);
            }
        }
    }

    private static KeyMapping key(String name, int keyCode) {
        return new KeyMapping("key.methodology_tools." + name, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, keyCode, CATEGORY);
    }
}
