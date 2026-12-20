package com.methodology.tools.registry;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.MethodologyRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MethodologyTools.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.methodology_tools"))
                    .icon(() -> ModItems.TERRABREAKER.get().withHead(ModRegistries.CRYSTALLINE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.TOOL_BINDING);
                        ModItems.BASES.forEach(output::accept);
                        ModItems.HEADS.forEach(output::accept);
                        ModItems.MODULES.forEach(output::accept);
                        for (var tool : ModItems.TOOLS) {
                            for (HeadTier tier : MethodologyRegistries.HEAD_TIERS) {
                                output.accept(tool.get().withHead(tier));
                            }
                        }
                    })
                    .build());

    private ModCreativeTabs() {}
}
