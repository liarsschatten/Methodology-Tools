package com.methodology.tools.item;

import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.client.ToolTooltips;
import com.methodology.tools.logic.AreaMiningHelper;
import com.methodology.tools.logic.ModuleSlotHelper;
import com.methodology.tools.logic.SilkTouchHelper;
import com.methodology.tools.logic.ToolStatsCalculator;
import com.methodology.tools.registry.ModDataComponents;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * An assembled modular tool. Its {@link ToolType} is fixed per item; the head, the supplementary modules and
 * the modes live in the stack's data components. All stats come from {@link ToolStatsCalculator}.
 */
public class ModularToolItem extends Item {
    private final Supplier<ToolType> toolType;

    public ModularToolItem(Supplier<ToolType> toolType, Properties properties) {
        super(properties.stacksTo(1)
                .component(ModDataComponents.SUPPLEMENTARY, List.of())
                .component(ModDataComponents.MINING_MODE, MiningMode.SINGLE)
                .component(ModDataComponents.SILK_MODE, false));
        this.toolType = toolType;
    }

    public ToolType toolType() {
        return toolType.get();
    }

    /** Creates a fresh tool with the given head and no modules. */
    public ItemStack withHead(HeadTier tier) {
        ItemStack stack = new ItemStack(this);
        ModuleSlotHelper.setHead(stack, tier);
        return stack;
    }

    public static MiningMode miningMode(ItemStack stack) {
        return stack.getItem() instanceof ModularToolItem tool && tool.toolType().supportsAreaMining()
                ? stack.getOrDefault(ModDataComponents.MINING_MODE, MiningMode.SINGLE)
                : MiningMode.SINGLE;
    }

    // Mining and combat

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return ToolStatsCalculator.miningSpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return ToolStatsCalculator.isCorrectForDrops(stack, state);
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return ToolStatsCalculator.attributeModifiers(stack);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !(player.isCreative() && toolType().canPerform(ItemAbilities.SWORD_DIG));
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level instanceof ServerLevel serverLevel) {
            for (SupplementaryModule module : ModuleSlotHelper.activeModules(stack)) {
                module.onBlockBroken(stack, serverLevel, state, pos, miner);
            }
        }
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel serverLevel) {
            for (SupplementaryModule module : ModuleSlotHelper.activeModules(stack)) {
                module.onHit(stack, serverLevel, target, attacker);
            }
        }
        return true;
    }

    // Right-click actions

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility ability) {
        return toolType().canPerform(ability) && ModuleSlotHelper.head(stack).isPresent();
    }

    /**
     * Delegates to the vanilla tools, which look up the result through {@link #canPerformAction} on the held
     * stack, so modded tool interactions keep working.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        ToolType type = toolType();
        boolean sneaking = context.isSecondaryUseActive();
        if (type.canPerform(ItemAbilities.HOE_TILL) && (sneaking || !type.tillRequiresSneak())) {
            InteractionResult result = AreaMiningHelper.till(context);
            if (result.consumesAction()) {
                return result;
            }
        }
        if (type.canPerform(ItemAbilities.AXE_STRIP)) {
            InteractionResult result = Items.IRON_AXE.useOn(context);
            if (result.consumesAction()) {
                return result;
            }
        }
        // Sneaking means "till" on multitools, so a failed till must not turn into a path.
        if (type.canPerform(ItemAbilities.SHOVEL_FLATTEN) && !(sneaking && type.tillRequiresSneak())) {
            return Items.IRON_SHOVEL.useOn(context);
        }
        return InteractionResult.PASS;
    }

    // Unbreakable

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    // Enchanting

    /** Vanilla only allows items with durability in the enchanting table. */
    @Override
    public boolean isEnchantable(ItemStack stack) {
        return ModuleSlotHelper.head(stack).isPresent();
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return ModuleSlotHelper.head(stack).map(HeadTier::getEnchantmentValue).orElse(0);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (enchantment.is(Enchantments.UNBREAKING) || enchantment.is(Enchantments.MENDING)) {
            return false;
        }
        if (enchantment.is(Enchantments.SWEEPING_EDGE) && !toolType().canPerform(ItemAbilities.SWORD_SWEEP)) {
            return false;
        }
        return super.supportsEnchantment(stack, enchantment);
    }

    /**
     * Reports Silk Touch while silk mode is on, without storing it on the stack. The drops are handled by the loot
     * modifier; this covers the effects outside loot tables: no ore XP, no melting ice, no silverfish, calm bees.
     */
    @Override
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        int level = super.getEnchantmentLevel(stack, enchantment);
        return enchantment.is(Enchantments.SILK_TOUCH) && SilkTouchHelper.isActive(stack) ? Math.max(1, level) : level;
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, RegistryLookup<Enchantment> lookup) {
        ItemEnchantments enchantments = super.getAllEnchantments(stack, lookup);
        return SilkTouchHelper.isActive(stack) ? SilkTouchHelper.withSilkTouch(enchantments, lookup) : enchantments;
    }

    // Display

    @Override
    public Component getName(ItemStack stack) {
        Component base = super.getName(stack);
        return ModuleSlotHelper.head(stack)
                .<Component>map(tier -> Component.translatable("item.methodology_tools.tool_name", tier.displayName(), base))
                .orElse(base);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ToolTooltips.appendTool(stack, toolType(), tooltip::add);
    }
}
