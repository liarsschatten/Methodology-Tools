package com.methodology.tools.client;

import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.MethodologyRegistries;
import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.logic.ModuleSlotHelper;
import com.methodology.tools.logic.ToolStatsCalculator;
import com.methodology.tools.registry.ModDataComponents;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Tooltip contents. Item classes call this, so it must not reference client-only Minecraft classes. */
public final class ToolTooltips {
    private static final String PREFIX = "tooltip.methodology_tools.";

    private ToolTooltips() {}

    public static void appendTool(ItemStack stack, ToolType type, Consumer<Component> tooltip) {
        Optional<HeadTier> head = ModuleSlotHelper.head(stack);
        if (head.isPresent()) {
            HeadTier tier = head.get();
            tooltip.accept(line("head", tier.displayName().withColor(tier.color())));
        } else {
            tooltip.accept(Component.translatable(PREFIX + "no_head").withStyle(ChatFormatting.RED));
        }

        List<ResourceLocation> installed = ModuleSlotHelper.installedIds(stack);
        tooltip.accept(line("modules", installed.size(), type.slots()));
        for (ResourceLocation id : installed) {
            MutableComponent name = MethodologyRegistries.SUPPLEMENTARY_MODULES.getOptional(id)
                    .map(SupplementaryModule::displayName)
                    .orElseGet(() -> Component.translatable(Util.makeDescriptionId("supplementary_module", id)));
            tooltip.accept(Component.literal("  ").append(name.withStyle(ChatFormatting.BLUE)));
        }

        tooltip.accept(line("mining_speed", number(ToolStatsCalculator.miningSpeed(stack))));
        tooltip.accept(line("attack_damage", number(ToolStatsCalculator.attackDamage(stack))));
        if (type.supportsAreaMining()) {
            tooltip.accept(line("mining_mode", value(ModularToolItem.miningMode(stack).displayName())));
        }
        if (type.supportsSilkMode()) {
            boolean silk = stack.getOrDefault(ModDataComponents.SILK_MODE, false);
            tooltip.accept(line("silk_mode",
                    value(Component.translatable(silk ? "silk_mode.methodology_tools.on" : "silk_mode.methodology_tools.off"))));
        }
        tooltip.accept(Component.translatable(PREFIX + "unbreakable").withStyle(ChatFormatting.GOLD));
    }

    public static void appendModule(SupplementaryModule module, Consumer<Component> tooltip) {
        module.appendTooltip(tooltip);
        List<Component> types = MethodologyRegistries.TOOL_TYPES.stream()
                .filter(type -> ModuleSlotHelper.isAllowed(type, module))
                .<Component>map(ToolType::displayName).toList();
        if (!types.isEmpty()) {
            tooltip.accept(line("fits", value(ComponentUtils.formatList(types, Component.literal(", ")))));
        }
    }

    private static MutableComponent line(String key, Object... args) {
        return Component.translatable(PREFIX + key, args).withStyle(ChatFormatting.GRAY);
    }

    private static Component value(Component component) {
        return component.copy().withStyle(ChatFormatting.WHITE);
    }

    private static Component number(float number) {
        return value(Component.literal(ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(number)));
    }
}
