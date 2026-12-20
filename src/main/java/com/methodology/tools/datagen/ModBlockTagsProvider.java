package com.methodology.tools.datagen;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.MethodologyTags;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

final class ModBlockTagsProvider extends BlockTagsProvider {
    /** Every vanilla tier is below Voidbound, so none of them may harvest Voidbound or Singularity blocks. */
    private static final List<TagKey<Block>> VANILLA_TIERS = List.of(
            BlockTags.INCORRECT_FOR_WOODEN_TOOL, BlockTags.INCORRECT_FOR_GOLD_TOOL, BlockTags.INCORRECT_FOR_STONE_TOOL,
            BlockTags.INCORRECT_FOR_IRON_TOOL, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, BlockTags.INCORRECT_FOR_NETHERITE_TOOL);

    ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries, ExistingFileHelper files) {
        super(output, registries, MethodologyTools.MOD_ID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(MethodologyTags.MINEABLE_WITH_DAGGER).add(Blocks.COBWEB);

        tag(MethodologyTags.NEEDS_VOIDBOUND_TOOL);
        tag(MethodologyTags.NEEDS_SINGULARITY_TOOL);
        tag(MethodologyTags.INCORRECT_FOR_VOIDBOUND_TOOL).addTag(MethodologyTags.NEEDS_SINGULARITY_TOOL);
        tag(MethodologyTags.INCORRECT_FOR_SINGULARITY_TOOL);
        for (TagKey<Block> tier : VANILLA_TIERS) {
            tag(tier).addTag(MethodologyTags.NEEDS_VOIDBOUND_TOOL).addTag(MethodologyTags.NEEDS_SINGULARITY_TOOL);
        }
    }
}
