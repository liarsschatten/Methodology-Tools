package com.methodology.tools.recipe;

import com.methodology.tools.api.HeadTier;
import com.methodology.tools.item.HeadModuleItem;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.item.SupplementaryModuleItem;
import com.methodology.tools.logic.ModuleSlotHelper;
import com.methodology.tools.registry.ModRecipes;
import javax.annotation.Nullable;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Shapeless recipe that changes the parts of a tool:
 * <ul>
 *   <li>tool + head module: swaps the head and returns the old one;</li>
 *   <li>tool + supplementary module: installs the module;</li>
 *   <li>tool alone: removes and returns the most recently installed module.</li>
 * </ul>
 */
public class ModuleInstallRecipe extends CustomRecipe {
    public ModuleInstallRecipe(CraftingBookCategory category) {
        super(category);
    }

    /** The occupied slots of a candidate grid. {@code part} is empty and {@code partSlot} -1 if the tool is alone. */
    private record Parts(ItemStack tool, int toolSlot, ItemStack part, int partSlot) {}

    @Nullable
    private static Parts find(CraftingInput input) {
        int toolSlot = -1;
        int partSlot = -1;
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (toolSlot < 0 && stack.getItem() instanceof ModularToolItem) {
                toolSlot = slot;
            } else if (partSlot < 0) {
                partSlot = slot;
            } else {
                return null;
            }
        }
        return toolSlot < 0 ? null
                : new Parts(input.getItem(toolSlot), toolSlot, partSlot < 0 ? ItemStack.EMPTY : input.getItem(partSlot), partSlot);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !apply(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return apply(input);
    }

    /** Returns the resulting tool, or an empty stack if the parts don't fit together. */
    private static ItemStack apply(CraftingInput input) {
        Parts parts = find(input);
        if (parts == null) {
            return ItemStack.EMPTY;
        }
        ItemStack tool = parts.tool();
        if (parts.part().isEmpty()) {
            return ModuleSlotHelper.installedIds(tool).isEmpty() ? ItemStack.EMPTY : ModuleSlotHelper.withoutLastModule(tool);
        }
        if (parts.part().getItem() instanceof HeadModuleItem head) {
            HeadTier tier = head.tier();
            if (ModuleSlotHelper.head(tool).filter(tier::equals).isPresent()) {
                return ItemStack.EMPTY;
            }
            ItemStack result = tool.copyWithCount(1);
            ModuleSlotHelper.setHead(result, tier);
            return result;
        }
        if (parts.part().getItem() instanceof SupplementaryModuleItem item && ModuleSlotHelper.canInstall(tool, item.module())) {
            return ModuleSlotHelper.withModule(tool, item.module());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        Parts parts = find(input);
        if (parts == null) {
            return remaining;
        }
        if (parts.part().isEmpty()) {
            remaining.set(parts.toolSlot(), ModuleSlotHelper.lastModuleItem(parts.tool()));
        } else if (parts.part().getItem() instanceof HeadModuleItem) {
            ModuleSlotHelper.head(parts.tool()).ifPresent(old -> remaining.set(parts.partSlot(), new ItemStack(old.headItem())));
        }
        return remaining;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.MODULE_INSTALL.get();
    }
}
