package com.methodology.tools.item;

import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.config.ToolsConfig;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.ItemLike;

public final class MiningSpeedModule extends SupplementaryModule {
    public MiningSpeedModule(Supplier<? extends ItemLike> moduleItem) {
        super(moduleItem);
    }

    @Override
    public float modifyMiningSpeed(ItemStack tool, float speed) {
        return speed * ToolsConfig.miningSpeedMultiplier();
    }

    @Override
    public void appendTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("tooltip.methodology_tools.module.mining_speed",
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(ToolsConfig.miningSpeedMultiplier()))
                .withStyle(ChatFormatting.BLUE));
    }
}
