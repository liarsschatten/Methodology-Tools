package com.methodology.tools.logic;

import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.registry.ModDataComponents;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/** The built-in Silk Touch mode, which works without the enchantment being on the tool. */
public final class SilkTouchHelper {
    private SilkTouchHelper() {}

    public static boolean isActive(ItemStack stack) {
        return stack.getItem() instanceof ModularToolItem tool
                && tool.toolType().supportsSilkMode()
                && stack.getOrDefault(ModDataComponents.SILK_MODE, false);
    }

    /** Adds Silk Touch I unless it is already present, or the enchantment was removed by a datapack. */
    public static ItemEnchantments withSilkTouch(ItemEnchantments enchantments, RegistryLookup<Enchantment> lookup) {
        return lookup.get(Enchantments.SILK_TOUCH).map(silkTouch -> {
            ItemEnchantments.Mutable result = new ItemEnchantments.Mutable(enchantments);
            result.upgrade(silkTouch, 1);
            return result.toImmutable();
        }).orElse(enchantments);
    }

    /**
     * Rolls the queried block loot table again with a copy of the tool that carries Silk Touch instead of silk mode.
     *
     * <p>The table is rolled without global loot modifiers: the modifiers that follow ours still run on the returned
     * drops, so running them here as well would apply them twice.
     */
    public static ObjectArrayList<ItemStack> rollWithSilkTouch(LootContext context) {
        ServerLevel level = context.getLevel();
        ItemStack tool = context.getParam(LootContextParams.TOOL).copy();
        tool.remove(ModDataComponents.SILK_MODE);
        tool.set(DataComponents.ENCHANTMENTS,
                withSilkTouch(tool.getTagEnchantments(), level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)));

        LootParams original = context.params;
        Map<LootContextParam<?>, Object> params = new IdentityHashMap<>(original.params);
        params.put(LootContextParams.TOOL, tool);
        LootParams silkParams = new LootParams(level, params, original.dynamicDrops, original.getLuck());

        LootTable table = level.getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, context.getQueriedLootTableId()));
        ObjectArrayList<ItemStack> drops = new ObjectArrayList<>();
        table.getRandomItemsRaw(silkParams, LootTable.createStackSplitter(level, drops::add));
        return drops;
    }
}
