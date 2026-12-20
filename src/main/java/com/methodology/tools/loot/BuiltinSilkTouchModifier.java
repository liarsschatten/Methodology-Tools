package com.methodology.tools.loot;

import com.methodology.tools.logic.SilkTouchHelper;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;

/** Replaces block drops with their Silk Touch version if the tool has silk mode switched on. */
public class BuiltinSilkTouchModifier extends LootModifier {
    public static final MapCodec<BuiltinSilkTouchModifier> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, BuiltinSilkTouchModifier::new));

    public BuiltinSilkTouchModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        // Only block loot tables provide a block state; fishing, for example, has a tool but no block.
        if (tool == null || !context.hasParam(LootContextParams.BLOCK_STATE) || !SilkTouchHelper.isActive(tool)
                || context.getQueriedLootTableId().equals(LootTableIdCondition.UNKNOWN_LOOT_TABLE)) {
            return generatedLoot;
        }
        return SilkTouchHelper.rollWithSilkTouch(context);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
