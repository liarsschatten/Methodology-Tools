package com.methodology.tools.registry;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.item.MiningMode;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(MethodologyTools.MOD_ID);

    /** ID of the installed head tier. A plain ID keeps the stack loadable if the addon owning the tier is removed. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> HEAD =
            COMPONENTS.registerComponentType("head", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    /** IDs of the installed supplementary modules, in installation order. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<ResourceLocation>>> SUPPLEMENTARY =
            COMPONENTS.registerComponentType("supplementary", builder -> builder
                    .persistent(ResourceLocation.CODEC.listOf())
                    .networkSynchronized(ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list())));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MiningMode>> MINING_MODE =
            COMPONENTS.registerComponentType("mining_mode", builder -> builder
                    .persistent(MiningMode.CODEC)
                    .networkSynchronized(MiningMode.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SILK_MODE =
            COMPONENTS.registerComponentType("silk_mode", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    private ModDataComponents() {}
}
