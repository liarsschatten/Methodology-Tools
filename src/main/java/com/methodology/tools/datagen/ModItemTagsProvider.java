package com.methodology.tools.datagen;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.MethodologyTags;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.registry.ModItems;
import com.methodology.tools.registry.ModRegistries;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;

final class ModItemTagsProvider extends ItemTagsProvider {
    ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries,
            CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper files) {
        super(output, registries, blockTags, MethodologyTools.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        allow(ModRegistries.PICKAXE, ModItems.MINING_SPEED_MODULE);
        allow(ModRegistries.AXE, ModItems.MINING_SPEED_MODULE, ModItems.DAMAGE_MULTIPLIER_MODULE);
        allow(ModRegistries.SHOVEL, ModItems.MINING_SPEED_MODULE);
        allow(ModRegistries.HOE, ModItems.MINING_SPEED_MODULE);
        allow(ModRegistries.TERRABREAKER, ModItems.MINING_SPEED_MODULE);
        allow(ModRegistries.DAGGER, ModItems.DAMAGE_MULTIPLIER_MODULE);

        // The tools are left out of minecraft:pickaxes, minecraft:swords and so on, because those tags
        // feed minecraft:enchantable/durability and would allow Unbreaking and Mending.
        ItemLike[] mining = {ModItems.PICKAXE, ModItems.AXE, ModItems.SHOVEL, ModItems.HOE, ModItems.TERRABREAKER};
        addAll(ItemTags.MINING_ENCHANTABLE, mining);
        addAll(ItemTags.MINING_LOOT_ENCHANTABLE, mining);
        addAll(ItemTags.SHARP_WEAPON_ENCHANTABLE, ModItems.AXE, ModItems.TERRABREAKER, ModItems.DAGGER);
        addAll(ItemTags.SWORD_ENCHANTABLE, ModItems.DAGGER);
        addAll(ItemTags.VANISHING_ENCHANTABLE, ModItems.TOOLS.toArray(ItemLike[]::new));

        addAll(ItemTags.BREAKS_DECORATED_POTS, ModItems.TOOLS.toArray(ItemLike[]::new));
        addAll(ItemTags.CLUSTER_MAX_HARVESTABLES, ModItems.PICKAXE, ModItems.TERRABREAKER);
        addAll(Tags.Items.MINING_TOOL_TOOLS, ModItems.PICKAXE, ModItems.TERRABREAKER);
        addAll(Tags.Items.MELEE_WEAPON_TOOLS, ModItems.AXE, ModItems.TERRABREAKER, ModItems.DAGGER);
    }

    private void allow(DeferredHolder<ToolType, ToolType> type, ItemLike... modules) {
        addAll(MethodologyTags.allowedFor(type.getId()), modules);
    }

    private void addAll(TagKey<Item> tag, ItemLike... items) {
        var builder = tag(tag);
        for (ItemLike item : items) {
            builder.add(item.asItem());
        }
    }
}
