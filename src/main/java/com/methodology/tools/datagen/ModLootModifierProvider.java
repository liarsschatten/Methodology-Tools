package com.methodology.tools.datagen;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.loot.BuiltinSilkTouchModifier;
import com.methodology.tools.registry.ModDataComponents;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;

final class ModLootModifierProvider extends GlobalLootModifierProvider {
    ModLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, MethodologyTools.MOD_ID);
    }

    @Override
    protected void start() {
        // No loot table condition, so the modifier applies to every block. The modifier itself skips other loot.
        add("builtin_silk_touch", new BuiltinSilkTouchModifier(new LootItemCondition[] {
            MatchTool.toolMatches(ItemPredicate.Builder.item().hasComponents(
                    DataComponentPredicate.builder().expect(ModDataComponents.SILK_MODE.get(), true).build())).build()
        }));
    }
}
