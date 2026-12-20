package com.methodology.tools.registry;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.recipe.ModuleInstallRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, MethodologyTools.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<ModuleInstallRecipe>> MODULE_INSTALL =
            SERIALIZERS.register("module_install", () -> new SimpleCraftingRecipeSerializer<>(ModuleInstallRecipe::new));

    private ModRecipes() {}
}
