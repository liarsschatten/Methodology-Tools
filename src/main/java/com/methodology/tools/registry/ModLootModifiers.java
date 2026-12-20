package com.methodology.tools.registry;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.loot.BuiltinSilkTouchModifier;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModLootModifiers {
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MethodologyTools.MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<BuiltinSilkTouchModifier>> BUILTIN_SILK_TOUCH =
            SERIALIZERS.register("builtin_silk_touch", () -> BuiltinSilkTouchModifier.CODEC);

    private ModLootModifiers() {}
}
