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

public final class DamageMultiplierModule extends SupplementaryModule {
    public DamageMultiplierModule(Supplier<? extends ItemLike> moduleItem) {
        super(moduleItem);
    }

    @Override
    public float modifyAttackDamage(ItemStack tool, float damage) {
        return damage * ToolsConfig.damageMultiplier();
    }

    @Override
    public void appendTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("tooltip.methodology_tools.module.damage_multiplier",
                ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(ToolsConfig.damageMultiplier()))
                .withStyle(ChatFormatting.BLUE));
    }
}
