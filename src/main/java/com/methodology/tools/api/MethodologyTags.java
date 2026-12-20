package com.methodology.tools.api;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Tags used by the modular tool system, plus helpers to derive the {@code allowed_for} tags. */
public final class MethodologyTags {
    /** Path prefix shared by every tag returned from {@link #allowedFor(ResourceLocation)}. */
    public static final String ALLOWED_FOR_PREFIX = "supplementary/allowed_for/";

    /** Blocks that need at least a Voidbound head to drop. Empty by default; series mods fill it. */
    public static final TagKey<Block> NEEDS_VOIDBOUND_TOOL = block("needs_voidbound_tool");
    /** Blocks that need at least a Singularity head to drop. Empty by default; series mods fill it. */
    public static final TagKey<Block> NEEDS_SINGULARITY_TOOL = block("needs_singularity_tool");
    /** Blocks a Voidbound head cannot harvest. */
    public static final TagKey<Block> INCORRECT_FOR_VOIDBOUND_TOOL = block("incorrect_for_voidbound_tool");
    /** Blocks a Singularity head cannot harvest. */
    public static final TagKey<Block> INCORRECT_FOR_SINGULARITY_TOOL = block("incorrect_for_singularity_tool");
    /** Blocks the Dagger mines efficiently (cobwebs). */
    public static final TagKey<Block> MINEABLE_WITH_DAGGER = block("mineable/dagger");

    private MethodologyTags() {}

    /**
     * Returns the item tag listing the supplementary modules a tool type accepts. For a type
     * {@code namespace:path} this is {@code namespace:supplementary/allowed_for/path}.
     *
     * @param toolTypeId registry ID of the tool type
     * @return the tag to extend in order to make a module installable into that type
     */
    public static TagKey<Item> allowedFor(ResourceLocation toolTypeId) {
        return ItemTags.create(toolTypeId.withPrefix(ALLOWED_FOR_PREFIX));
    }

    private static TagKey<Block> block(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(MethodologyRegistries.NAMESPACE, path));
    }
}
