package com.methodology.tools.datagen;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.item.ToolBaseItem;
import com.methodology.tools.recipe.ModuleInstallRecipe;
import com.methodology.tools.registry.ModItems;
import com.methodology.tools.registry.ModRegistries;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;

/** Temporary vanilla-resource recipes. The IDs are stable, so later series mods can replace them one by one. */
final class ModRecipeProvider extends RecipeProvider {
    ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TOOL_BINDING)
                .requires(Ingredient.of(Tags.Items.STRINGS), 2)
                .requires(Tags.Items.NUGGETS_IRON)
                .requires(Tags.Items.RODS_WOODEN)
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON))
                .save(output, MethodologyTools.id("component/tool_binding"));

        toolBases(output);
        heads(output);
        modules(output);

        for (int i = 0; i < ModItems.TOOLS.size(); i++) {
            ToolBaseItem base = ModItems.BASES.get(i).get();
            ModularToolItem tool = ModItems.TOOLS.get(i).get();
            ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, tool.withHead(ModRegistries.FERRIC.get()))
                    .requires(base)
                    .requires(ModItems.FERRIC_HEAD)
                    .unlockedBy("has_base", has(base))
                    .save(output, MethodologyTools.id("tool/" + ModItems.TOOLS.get(i).getId().getPath()));
        }

        SpecialRecipeBuilder.special(ModuleInstallRecipe::new).save(output, MethodologyTools.id("module_install"));
    }

    private static void toolBases(RecipeOutput output) {
        base(output, ModItems.PICKAXE_BASE, "pickaxe", "ITI", " S ", " S ");
        base(output, ModItems.AXE_BASE, "axe", "IT", "IS", " S");
        base(output, ModItems.SHOVEL_BASE, "shovel", "I", "T", "S");
        base(output, ModItems.HOE_BASE, "hoe", "II", " T", " S");
        base(output, ModItems.TERRABREAKER_BASE, "terrabreaker", "ITI", "ISI", "STS");
        base(output, ModItems.DAGGER_BASE, "dagger", " I", "ST");
    }

    private static void base(RecipeOutput output, ItemLike result, String type, String... pattern) {
        ShapedRecipeBuilder builder = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, result)
                .define('I', Tags.Items.INGOTS_IRON)
                .define('T', ModItems.TOOL_BINDING)
                .define('S', Tags.Items.RODS_WOODEN);
        for (String row : pattern) {
            builder.pattern(row);
        }
        builder.unlockedBy("has_binding", has(ModItems.TOOL_BINDING)).save(output, MethodologyTools.id("tool_base/" + type));
    }

    private static void heads(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.FERRIC_HEAD)
                .define('I', Tags.Items.INGOTS_IRON)
                .define('B', Tags.Items.STORAGE_BLOCKS_IRON)
                .pattern(" I ").pattern("IBI").pattern(" I ")
                .unlockedBy("has_iron", has(Tags.Items.INGOTS_IRON))
                .save(output, MethodologyTools.id("head/ferric"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.CRYSTALLINE_HEAD)
                .define('D', Tags.Items.GEMS_DIAMOND)
                .define('H', ModItems.FERRIC_HEAD)
                .pattern(" D ").pattern("DHD").pattern(" D ")
                .unlockedBy("has_previous_head", has(ModItems.FERRIC_HEAD))
                .save(output, MethodologyTools.id("head/crystalline"));
        SmithingTransformRecipeBuilder.smithing(
                        Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                        Ingredient.of(ModItems.CRYSTALLINE_HEAD),
                        Ingredient.of(Tags.Items.INGOTS_NETHERITE),
                        RecipeCategory.TOOLS, ModItems.INFERNAL_HEAD.get())
                .unlocks("has_previous_head", has(ModItems.CRYSTALLINE_HEAD))
                .save(output, MethodologyTools.id("head/infernal"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.VOIDBOUND_HEAD)
                .define('S', Items.SHULKER_SHELL)
                .define('B', Items.DRAGON_BREATH)
                .define('P', Tags.Items.ENDER_PEARLS)
                .define('H', ModItems.INFERNAL_HEAD)
                .define('E', Items.END_STONE_BRICKS)
                .pattern("SBS").pattern("PHP").pattern("E E")
                .unlockedBy("has_previous_head", has(ModItems.INFERNAL_HEAD))
                .save(output, MethodologyTools.id("head/voidbound"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.SINGULARITY_HEAD)
                .define('E', Items.ECHO_SHARD)
                .define('N', Tags.Items.NETHER_STARS)
                .define('H', ModItems.VOIDBOUND_HEAD)
                .define('C', Items.HEAVY_CORE)
                .pattern("ENE").pattern(" H ").pattern("ECE")
                .unlockedBy("has_previous_head", has(ModItems.VOIDBOUND_HEAD))
                .save(output, MethodologyTools.id("head/singularity"));
    }

    private static void modules(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.MINING_SPEED_MODULE)
                .define('F', Tags.Items.FEATHERS)
                .define('G', Tags.Items.INGOTS_GOLD)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('S', Items.SUGAR)
                .pattern(" F ").pattern("GRG").pattern(" S ")
                .unlockedBy("has_gold", has(Tags.Items.INGOTS_GOLD))
                .save(output, MethodologyTools.id("module/mining_speed"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.DAMAGE_MULTIPLIER_MODULE)
                .define('F', Items.FLINT)
                .define('I', Tags.Items.INGOTS_IRON)
                .define('Q', Tags.Items.GEMS_QUARTZ)
                .define('B', Items.BLAZE_POWDER)
                .pattern(" F ").pattern("IQI").pattern(" B ")
                .unlockedBy("has_quartz", has(Tags.Items.GEMS_QUARTZ))
                .save(output, MethodologyTools.id("module/damage_multiplier"));
    }
}
