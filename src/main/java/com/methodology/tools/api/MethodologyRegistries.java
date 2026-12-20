package com.methodology.tools.api;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegistryBuilder;

/**
 * The custom registries of Methodology Tools. Use the keys with
 * {@link net.neoforged.neoforge.registries.DeferredRegister#create(ResourceKey, String)} to add entries.
 */
public final class MethodologyRegistries {
    /** Namespace of all built-in content. */
    public static final String NAMESPACE = "methodology_tools";

    /** Key of the {@link ToolType} registry, {@code methodology_tools:tool_type}. */
    public static final ResourceKey<Registry<ToolType>> TOOL_TYPE_KEY = key("tool_type");
    /** Key of the {@link HeadTier} registry, {@code methodology_tools:head_tier}. */
    public static final ResourceKey<Registry<HeadTier>> HEAD_TIER_KEY = key("head_tier");
    /** Key of the {@link SupplementaryModule} registry, {@code methodology_tools:supplementary_module}. */
    public static final ResourceKey<Registry<SupplementaryModule>> SUPPLEMENTARY_MODULE_KEY = key("supplementary_module");

    /** All registered tool types. */
    public static final Registry<ToolType> TOOL_TYPES = new RegistryBuilder<>(TOOL_TYPE_KEY).sync(true).create();
    /** All registered head tiers. */
    public static final Registry<HeadTier> HEAD_TIERS = new RegistryBuilder<>(HEAD_TIER_KEY).sync(true).create();
    /** All registered supplementary modules. */
    public static final Registry<SupplementaryModule> SUPPLEMENTARY_MODULES =
            new RegistryBuilder<>(SUPPLEMENTARY_MODULE_KEY).sync(true).create();

    private MethodologyRegistries() {}

    private static <T> ResourceKey<Registry<T>> key(String path) {
        return ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(NAMESPACE, path));
    }
}
