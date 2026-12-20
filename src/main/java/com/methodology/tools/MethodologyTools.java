package com.methodology.tools;

import com.methodology.tools.api.MethodologyRegistries;
import com.methodology.tools.config.ToolsConfig;
import com.methodology.tools.network.ModNetworking;
import com.methodology.tools.registry.ModCreativeTabs;
import com.methodology.tools.registry.ModDataComponents;
import com.methodology.tools.registry.ModItems;
import com.methodology.tools.registry.ModLootModifiers;
import com.methodology.tools.registry.ModRecipes;
import com.methodology.tools.registry.ModRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.NewRegistryEvent;

@Mod(MethodologyTools.MOD_ID)
public final class MethodologyTools {
    public static final String MOD_ID = MethodologyRegistries.NAMESPACE;

    public MethodologyTools(IEventBus modBus, ModContainer container) {
        modBus.addListener(NewRegistryEvent.class, event -> {
            event.register(MethodologyRegistries.TOOL_TYPES);
            event.register(MethodologyRegistries.HEAD_TIERS);
            event.register(MethodologyRegistries.SUPPLEMENTARY_MODULES);
        });
        modBus.addListener(ModNetworking::register);

        ModDataComponents.COMPONENTS.register(modBus);
        ModRegistries.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModRecipes.SERIALIZERS.register(modBus);
        ModLootModifiers.SERIALIZERS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);

        container.registerConfig(ModConfig.Type.COMMON, ToolsConfig.SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
