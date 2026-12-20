package com.methodology.tools.client;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.HeadTier;
import com.methodology.tools.item.HeadModuleItem;
import com.methodology.tools.logic.ModuleSlotHelper;
import com.methodology.tools.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client entry point: model properties, tints, keybinds and the config screen. */
@Mod(value = MethodologyTools.MOD_ID, dist = Dist.CLIENT)
public final class ClientSetup {
    /** 1 if a head is installed. */
    public static final ResourceLocation HEAD_PROPERTY = MethodologyTools.id("has_head");
    /** 1 if at least one supplementary module is installed. */
    public static final ResourceLocation MODULES_PROPERTY = MethodologyTools.id("has_modules");

    private static final int HEAD_LAYER = 1;
    private static final int NO_TINT = -1;

    public ClientSetup(IEventBus modBus, ModContainer container) {
        modBus.addListener(ClientSetup::onClientSetup);
        modBus.addListener(ClientSetup::registerColors);
        modBus.addListener(ModKeyMappings::register);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModItems.TOOLS.forEach(tool -> {
            ItemProperties.register(tool.get(), HEAD_PROPERTY,
                    (stack, level, entity, seed) -> ModuleSlotHelper.head(stack).isPresent() ? 1.0F : 0.0F);
            ItemProperties.register(tool.get(), MODULES_PROPERTY,
                    (stack, level, entity, seed) -> ModuleSlotHelper.installedIds(stack).isEmpty() ? 0.0F : 1.0F);
        }));
    }

    private static void registerColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> layer == HEAD_LAYER
                ? ModuleSlotHelper.head(stack).map(ClientSetup::tint).orElse(NO_TINT)
                : NO_TINT, ModItems.TOOLS.toArray(ItemLike[]::new));
        event.register((stack, layer) -> stack.getItem() instanceof HeadModuleItem head ? tint(head.tier()) : NO_TINT,
                ModItems.HEADS.toArray(ItemLike[]::new));
    }

    private static int tint(HeadTier tier) {
        return FastColor.ARGB32.opaque(tier.color());
    }
}
