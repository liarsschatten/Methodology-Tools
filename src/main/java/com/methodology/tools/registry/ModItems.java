package com.methodology.tools.registry;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.item.HeadModuleItem;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.item.SupplementaryModuleItem;
import com.methodology.tools.item.ToolBaseItem;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MethodologyTools.MOD_ID);

    public static final DeferredItem<Item> TOOL_BINDING = ITEMS.registerSimpleItem("tool_binding");

    // The registry holders are wrapped in lambdas because ModRegistries and ModItems refer to each other.
    public static final DeferredItem<ToolBaseItem> PICKAXE_BASE = base("pickaxe", () -> ModRegistries.PICKAXE.get());
    public static final DeferredItem<ToolBaseItem> AXE_BASE = base("axe", () -> ModRegistries.AXE.get());
    public static final DeferredItem<ToolBaseItem> SHOVEL_BASE = base("shovel", () -> ModRegistries.SHOVEL.get());
    public static final DeferredItem<ToolBaseItem> HOE_BASE = base("hoe", () -> ModRegistries.HOE.get());
    public static final DeferredItem<ToolBaseItem> TERRABREAKER_BASE = base("terrabreaker", () -> ModRegistries.TERRABREAKER.get());
    public static final DeferredItem<ToolBaseItem> DAGGER_BASE = base("dagger", () -> ModRegistries.DAGGER.get());

    public static final DeferredItem<HeadModuleItem> FERRIC_HEAD = head("ferric", () -> ModRegistries.FERRIC.get(), false);
    public static final DeferredItem<HeadModuleItem> CRYSTALLINE_HEAD = head("crystalline", () -> ModRegistries.CRYSTALLINE.get(), false);
    public static final DeferredItem<HeadModuleItem> INFERNAL_HEAD = head("infernal", () -> ModRegistries.INFERNAL.get(), true);
    public static final DeferredItem<HeadModuleItem> VOIDBOUND_HEAD = head("voidbound", () -> ModRegistries.VOIDBOUND.get(), true);
    public static final DeferredItem<HeadModuleItem> SINGULARITY_HEAD = head("singularity", () -> ModRegistries.SINGULARITY.get(), true);

    public static final DeferredItem<SupplementaryModuleItem> MINING_SPEED_MODULE =
            module("mining_speed_module", () -> ModRegistries.MINING_SPEED.get());
    public static final DeferredItem<SupplementaryModuleItem> DAMAGE_MULTIPLIER_MODULE =
            module("damage_multiplier_module", () -> ModRegistries.DAMAGE_MULTIPLIER.get());

    public static final DeferredItem<ModularToolItem> PICKAXE = tool("pickaxe", () -> ModRegistries.PICKAXE.get());
    public static final DeferredItem<ModularToolItem> AXE = tool("axe", () -> ModRegistries.AXE.get());
    public static final DeferredItem<ModularToolItem> SHOVEL = tool("shovel", () -> ModRegistries.SHOVEL.get());
    public static final DeferredItem<ModularToolItem> HOE = tool("hoe", () -> ModRegistries.HOE.get());
    public static final DeferredItem<ModularToolItem> TERRABREAKER = tool("terrabreaker", () -> ModRegistries.TERRABREAKER.get());
    public static final DeferredItem<ModularToolItem> DAGGER = tool("dagger", () -> ModRegistries.DAGGER.get());

    public static final List<DeferredItem<ToolBaseItem>> BASES =
            List.of(PICKAXE_BASE, AXE_BASE, SHOVEL_BASE, HOE_BASE, TERRABREAKER_BASE, DAGGER_BASE);
    public static final List<DeferredItem<HeadModuleItem>> HEADS =
            List.of(FERRIC_HEAD, CRYSTALLINE_HEAD, INFERNAL_HEAD, VOIDBOUND_HEAD, SINGULARITY_HEAD);
    public static final List<DeferredItem<SupplementaryModuleItem>> MODULES =
            List.of(MINING_SPEED_MODULE, DAMAGE_MULTIPLIER_MODULE);
    public static final List<DeferredItem<ModularToolItem>> TOOLS =
            List.of(PICKAXE, AXE, SHOVEL, HOE, TERRABREAKER, DAGGER);

    private ModItems() {}

    private static DeferredItem<ToolBaseItem> base(String type, Supplier<ToolType> toolType) {
        return ITEMS.registerItem(type + "_base", properties -> new ToolBaseItem(toolType, properties));
    }

    private static DeferredItem<HeadModuleItem> head(String tier, Supplier<HeadTier> headTier, boolean fireResistant) {
        return ITEMS.registerItem(tier + "_head", properties ->
                new HeadModuleItem(headTier, fireResistant ? properties.fireResistant() : properties));
    }

    private static DeferredItem<SupplementaryModuleItem> module(String name, Supplier<SupplementaryModule> module) {
        return ITEMS.registerItem(name, properties -> new SupplementaryModuleItem(module, properties));
    }

    private static DeferredItem<ModularToolItem> tool(String type, Supplier<ToolType> toolType) {
        return ITEMS.registerItem(type, properties -> new ModularToolItem(toolType, properties));
    }
}
