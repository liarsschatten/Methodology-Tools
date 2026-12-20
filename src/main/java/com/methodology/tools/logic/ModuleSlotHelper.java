package com.methodology.tools.logic;

import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.MethodologyRegistries;
import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

/** The only place that reads or changes the parts installed in a tool, including all slot and allowed checks. */
public final class ModuleSlotHelper {
    private ModuleSlotHelper() {}

    public static Optional<HeadTier> head(ItemStack tool) {
        return Optional.ofNullable(tool.get(ModDataComponents.HEAD)).flatMap(MethodologyRegistries.HEAD_TIERS::getOptional);
    }

    /** Installs a head in place and updates fire resistance to match it. */
    public static void setHead(ItemStack tool, HeadTier tier) {
        tool.set(ModDataComponents.HEAD, tier.id());
        if (tier.isFireResistant()) {
            tool.set(DataComponents.FIRE_RESISTANT, Unit.INSTANCE);
        } else {
            tool.remove(DataComponents.FIRE_RESISTANT);
        }
    }

    /** IDs of all installed modules in installation order. */
    public static List<ResourceLocation> installedIds(ItemStack tool) {
        return tool.getOrDefault(ModDataComponents.SUPPLEMENTARY, List.of());
    }

    /**
     * Modules that currently take effect, in installation order. Differs from the installed ones only if the slot
     * count was lowered in the config after installation, or if the addon owning a module was removed.
     */
    public static List<SupplementaryModule> activeModules(ItemStack tool) {
        List<ResourceLocation> ids = installedIds(tool);
        if (ids.isEmpty() || !(tool.getItem() instanceof ModularToolItem item)) {
            return List.of();
        }
        return ids.stream().limit(item.toolType().slots()).map(MethodologyRegistries.SUPPLEMENTARY_MODULES::get)
                .filter(Objects::nonNull).toList();
    }

    /** Whether the tool type accepts the module at all, according to its {@code allowed_for} tag. */
    public static boolean isAllowed(ToolType type, SupplementaryModule module) {
        return new ItemStack(module.moduleItem()).is(type.allowedModules());
    }

    /** Whether the module is allowed, a slot is free and the module is not installed yet. */
    public static boolean canInstall(ItemStack tool, SupplementaryModule module) {
        if (!(tool.getItem() instanceof ModularToolItem item)) {
            return false;
        }
        List<ResourceLocation> installed = installedIds(tool);
        return isAllowed(item.toolType(), module)
                && installed.size() < item.toolType().slots()
                && !installed.contains(module.id());
    }

    /** Returns a copy of the tool with the module added. Callers check {@link #canInstall} first. */
    public static ItemStack withModule(ItemStack tool, SupplementaryModule module) {
        List<ResourceLocation> ids = new ArrayList<>(installedIds(tool));
        ids.add(module.id());
        return withIds(tool, ids);
    }

    /** Returns a copy of the tool without its most recently installed module. The tool must have a module. */
    public static ItemStack withoutLastModule(ItemStack tool) {
        List<ResourceLocation> ids = installedIds(tool);
        return withIds(tool, ids.subList(0, ids.size() - 1));
    }

    /** Item of the most recently installed module, or an empty stack if there is none or it is unknown. */
    public static ItemStack lastModuleItem(ItemStack tool) {
        List<ResourceLocation> ids = installedIds(tool);
        return ids.isEmpty() ? ItemStack.EMPTY
                : MethodologyRegistries.SUPPLEMENTARY_MODULES.getOptional(ids.getLast())
                        .map(module -> new ItemStack(module.moduleItem())).orElse(ItemStack.EMPTY);
    }

    private static ItemStack withIds(ItemStack tool, List<ResourceLocation> ids) {
        ItemStack result = tool.copyWithCount(1);
        result.set(ModDataComponents.SUPPLEMENTARY, List.copyOf(ids));
        return result;
    }
}
