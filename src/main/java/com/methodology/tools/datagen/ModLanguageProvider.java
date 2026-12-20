package com.methodology.tools.datagen;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.api.ToolType;
import com.methodology.tools.client.ModKeyMappings;
import com.methodology.tools.registry.ModItems;
import com.methodology.tools.registry.ModRegistries;
import java.util.List;
import java.util.Locale;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

final class ModLanguageProvider extends LanguageProvider {
    private static final String TOOLTIP = "tooltip.methodology_tools.";
    private static final String CONFIG = "methodology_tools.configuration.";

    ModLanguageProvider(PackOutput output) {
        super(output, MethodologyTools.MOD_ID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.methodology_tools", "Methodology Tools");
        add("item.methodology_tools.tool_name", "%s %s");
        addItem(ModItems.TOOL_BINDING, "Tool Binding");

        for (var type : List.of(ModRegistries.PICKAXE, ModRegistries.AXE, ModRegistries.SHOVEL, ModRegistries.HOE,
                ModRegistries.TERRABREAKER, ModRegistries.DAGGER)) {
            toolType(type);
        }
        for (String tier : new String[] {"ferric", "crystalline", "infernal", "voidbound", "singularity"}) {
            add("head_tier.methodology_tools." + tier, capitalize(tier));
            add("item.methodology_tools." + tier + "_head", capitalize(tier) + " Head");
            add(CONFIG + tier, capitalize(tier));
        }
        module("mining_speed", "Mining Speed Module", "Mining speed ×%s");
        module("damage_multiplier", "Damage Multiplier Module", "Attack damage ×%s");

        add(TOOLTIP + "head", "Head: %s");
        add(TOOLTIP + "no_head", "No Head Module installed");
        add(TOOLTIP + "modules", "Modules: %s / %s");
        add(TOOLTIP + "mining_speed", "Mining Speed: %s");
        add(TOOLTIP + "attack_damage", "Attack Damage: %s");
        add(TOOLTIP + "mining_mode", "Mining Mode: %s");
        add(TOOLTIP + "silk_mode", "Silk Touch: %s");
        add(TOOLTIP + "unbreakable", "Unbreakable");
        add(TOOLTIP + "fits", "Fits: %s");

        add("mining_mode.methodology_tools.single", "Single");
        add("mining_mode.methodology_tools.area", "3x3");
        add("silk_mode.methodology_tools.on", "On");
        add("silk_mode.methodology_tools.off", "Off");
        add("message.methodology_tools.mining_mode", "Mining Mode: %s");
        add("message.methodology_tools.silk_mode", "Silk Touch: %s");

        add(ModKeyMappings.CATEGORY, "Methodology Tools");
        add(ModKeyMappings.TOGGLE_MINING_MODE.getName(), "Toggle 3x3 Mining");
        add(ModKeyMappings.TOGGLE_SILK_MODE.getName(), "Toggle Silk Touch");

        add(CONFIG + "title", "Methodology Tools");
        add(CONFIG + "section.methodology.tools.common.toml", "Common Settings");
        add(CONFIG + "section.methodology.tools.common.toml.title", "Methodology Tools Common Settings");
        add(CONFIG + "area_mining", "3x3 Mining");
        add(CONFIG + "hardness_multiplier", "Hardness Multiplier");
        add(CONFIG + "hardness_offset", "Hardness Offset");
        add(CONFIG + "backstab_bonus", "Backstab Bonus");
        add(CONFIG + "head_tiers", "Head Tiers");
        add(CONFIG + "mining_speed", "Mining Speed");
        add(CONFIG + "attack_damage_bonus", "Attack Damage Bonus");
        add(CONFIG + "modules", "Supplementary Modules");
        add(CONFIG + "mining_speed_multiplier", "Mining Speed Module Multiplier");
        add(CONFIG + "damage_multiplier", "Damage Multiplier Module Multiplier");
        add(CONFIG + "slots", "Supplementary Slots");
    }

    private void toolType(DeferredHolder<ToolType, ToolType> type) {
        String id = type.getId().getPath();
        String name = capitalize(id);
        add("tool_type.methodology_tools." + id, name);
        add("item.methodology_tools." + id, name);
        add("item.methodology_tools." + id + "_base", name + " Base");
        add(type.get().allowedModules(), "Modules allowed for " + name);
        add(CONFIG + id, name);
    }

    private void module(String id, String name, String effect) {
        add("supplementary_module.methodology_tools." + id, name);
        add("item.methodology_tools." + id + "_module", name);
        add(TOOLTIP + "module." + id, effect);
    }

    private static String capitalize(String id) {
        return id.substring(0, 1).toUpperCase(Locale.ROOT) + id.substring(1);
    }
}
