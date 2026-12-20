package com.methodology.tools.registry;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.MethodologyRegistries;
import com.methodology.tools.api.MethodologyTags;
import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.config.ToolsConfig;
import com.methodology.tools.item.DamageMultiplierModule;
import com.methodology.tools.item.MiningSpeedModule;
import java.util.Set;
import net.minecraft.tags.BlockTags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Built-in tool types, head tiers and supplementary modules. */
public final class ModRegistries {
    private static final DeferredRegister<ToolType> TOOL_TYPES =
            DeferredRegister.create(MethodologyRegistries.TOOL_TYPE_KEY, MethodologyTools.MOD_ID);
    private static final DeferredRegister<HeadTier> HEAD_TIERS =
            DeferredRegister.create(MethodologyRegistries.HEAD_TIER_KEY, MethodologyTools.MOD_ID);
    private static final DeferredRegister<SupplementaryModule> MODULES =
            DeferredRegister.create(MethodologyRegistries.SUPPLEMENTARY_MODULE_KEY, MethodologyTools.MOD_ID);

    /** Swords mine cobwebs at this speed regardless of their material. */
    private static final float COBWEB_SPEED = 15.0F;

    public static final DeferredHolder<ToolType, ToolType> PICKAXE = TOOL_TYPES.register("pickaxe", () -> ToolType.builder()
            .mineable(BlockTags.MINEABLE_WITH_PICKAXE)
            .abilities(ItemAbilities.DEFAULT_PICKAXE_ACTIONS)
            .attackSpeed(-2.8F).areaMining().silkMode()
            .slots(ToolsConfig::pickaxeSlots).build());
    public static final DeferredHolder<ToolType, ToolType> AXE = TOOL_TYPES.register("axe", () -> ToolType.builder()
            .mineable(BlockTags.MINEABLE_WITH_AXE)
            .abilities(ItemAbilities.DEFAULT_AXE_ACTIONS)
            .attackSpeed(-3.0F).areaMining().silkMode()
            .slots(ToolsConfig::axeSlots).build());
    public static final DeferredHolder<ToolType, ToolType> SHOVEL = TOOL_TYPES.register("shovel", () -> ToolType.builder()
            .mineable(BlockTags.MINEABLE_WITH_SHOVEL)
            .abilities(ItemAbilities.DEFAULT_SHOVEL_ACTIONS)
            .attackSpeed(-3.0F).areaMining().silkMode()
            .slots(ToolsConfig::shovelSlots).build());
    public static final DeferredHolder<ToolType, ToolType> HOE = TOOL_TYPES.register("hoe", () -> ToolType.builder()
            .mineable(BlockTags.MINEABLE_WITH_HOE)
            .abilities(ItemAbilities.DEFAULT_HOE_ACTIONS)
            .attackSpeed(-1.0F).areaMining().silkMode()
            .slots(ToolsConfig::hoeSlots).build());
    public static final DeferredHolder<ToolType, ToolType> TERRABREAKER = TOOL_TYPES.register("terrabreaker", () -> ToolType.builder()
            .mineable(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.MINEABLE_WITH_AXE,
                    BlockTags.MINEABLE_WITH_SHOVEL, BlockTags.MINEABLE_WITH_HOE)
            .abilities(ItemAbilities.DEFAULT_PICKAXE_ACTIONS)
            .abilities(ItemAbilities.DEFAULT_AXE_ACTIONS)
            .abilities(ItemAbilities.DEFAULT_SHOVEL_ACTIONS)
            .abilities(ItemAbilities.DEFAULT_HOE_ACTIONS)
            .attackSpeed(-3.0F).areaMining().silkMode().tillRequiresSneak()
            .slots(ToolsConfig::terrabreakerSlots).build());
    public static final DeferredHolder<ToolType, ToolType> DAGGER = TOOL_TYPES.register("dagger", () -> ToolType.builder()
            .mineable(MethodologyTags.MINEABLE_WITH_DAGGER)
            .abilities(Set.of(ItemAbilities.SWORD_DIG))
            .attackSpeed(-1.6F).minimumMiningSpeed(COBWEB_SPEED).backstab()
            .slots(ToolsConfig::daggerSlots).build());

    public static final DeferredHolder<HeadTier, HeadTier> FERRIC = HEAD_TIERS.register("ferric", () ->
            stats(ToolsConfig.FERRIC).incorrectBlocks(BlockTags.INCORRECT_FOR_IRON_TOOL)
                    .enchantmentValue(14).color(0xD8D8D8).headItem(ModItems.FERRIC_HEAD).build());
    public static final DeferredHolder<HeadTier, HeadTier> CRYSTALLINE = HEAD_TIERS.register("crystalline", () ->
            stats(ToolsConfig.CRYSTALLINE).incorrectBlocks(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)
                    .enchantmentValue(10).color(0x4AEDD9).headItem(ModItems.CRYSTALLINE_HEAD).build());
    public static final DeferredHolder<HeadTier, HeadTier> INFERNAL = HEAD_TIERS.register("infernal", () ->
            stats(ToolsConfig.INFERNAL).incorrectBlocks(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)
                    .enchantmentValue(15).color(0x4D3A3A).fireResistant().headItem(ModItems.INFERNAL_HEAD).build());
    public static final DeferredHolder<HeadTier, HeadTier> VOIDBOUND = HEAD_TIERS.register("voidbound", () ->
            stats(ToolsConfig.VOIDBOUND).incorrectBlocks(MethodologyTags.INCORRECT_FOR_VOIDBOUND_TOOL)
                    .enchantmentValue(18).color(0x9E5CE6).fireResistant().headItem(ModItems.VOIDBOUND_HEAD).build());
    public static final DeferredHolder<HeadTier, HeadTier> SINGULARITY = HEAD_TIERS.register("singularity", () ->
            stats(ToolsConfig.SINGULARITY).incorrectBlocks(MethodologyTags.INCORRECT_FOR_SINGULARITY_TOOL)
                    .enchantmentValue(22).color(0xFFD95A).fireResistant().headItem(ModItems.SINGULARITY_HEAD).build());

    public static final DeferredHolder<SupplementaryModule, SupplementaryModule> MINING_SPEED =
            MODULES.register("mining_speed", () -> new MiningSpeedModule(ModItems.MINING_SPEED_MODULE));
    public static final DeferredHolder<SupplementaryModule, SupplementaryModule> DAMAGE_MULTIPLIER =
            MODULES.register("damage_multiplier", () -> new DamageMultiplierModule(ModItems.DAMAGE_MULTIPLIER_MODULE));

    private ModRegistries() {}

    public static void register(IEventBus modBus) {
        TOOL_TYPES.register(modBus);
        HEAD_TIERS.register(modBus);
        MODULES.register(modBus);
    }

    private static HeadTier.Builder stats(ToolsConfig.TierStats stats) {
        return HeadTier.builder().speed(stats::miningSpeed).attackDamageBonus(stats::attackDamageBonus);
    }
}
