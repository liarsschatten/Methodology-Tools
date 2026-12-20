package com.methodology.tools.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Common config. Every accessor falls back to the default while the config file is not loaded yet. */
public final class ToolsConfig {
    /** Configurable stats of a head tier. */
    public record TierStats(ModConfigSpec.DoubleValue speed, ModConfigSpec.DoubleValue damage) {
        public double miningSpeed() {
            return read(speed);
        }

        public double attackDamageBonus() {
            return read(damage);
        }
    }

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.DoubleValue HARDNESS_MULTIPLIER;
    private static final ModConfigSpec.DoubleValue HARDNESS_OFFSET;
    private static final ModConfigSpec.BooleanValue BACKSTAB_ENABLED;

    public static final TierStats FERRIC;
    public static final TierStats CRYSTALLINE;
    public static final TierStats INFERNAL;
    public static final TierStats VOIDBOUND;
    public static final TierStats SINGULARITY;

    private static final ModConfigSpec.DoubleValue MINING_SPEED_MULTIPLIER;
    private static final ModConfigSpec.DoubleValue DAMAGE_MULTIPLIER;

    private static final ModConfigSpec.IntValue PICKAXE_SLOTS;
    private static final ModConfigSpec.IntValue AXE_SLOTS;
    private static final ModConfigSpec.IntValue SHOVEL_SLOTS;
    private static final ModConfigSpec.IntValue HOE_SLOTS;
    private static final ModConfigSpec.IntValue TERRABREAKER_SLOTS;
    private static final ModConfigSpec.IntValue DAGGER_SLOTS;

    public static final ModConfigSpec SPEC;

    static {
        BUILDER.comment("3x3 mining. An extra block is skipped if its hardness is above",
                "center hardness * hardness_multiplier + hardness_offset.").push("area_mining");
        HARDNESS_MULTIPLIER = BUILDER.defineInRange("hardness_multiplier", 2.0, 0.0, 1000.0);
        HARDNESS_OFFSET = BUILDER.defineInRange("hardness_offset", 1.0, 0.0, 1000.0);
        BUILDER.pop();

        BUILDER.push("dagger");
        BACKSTAB_ENABLED = BUILDER.comment("Daggers deal 25% more damage when hitting a mob from behind.")
                .define("backstab_bonus", true);
        BUILDER.pop();

        BUILDER.comment("Mining speed and attack damage bonus of each head tier.").push("head_tiers");
        FERRIC = tier("ferric", 6.0, 2.0);
        CRYSTALLINE = tier("crystalline", 8.0, 3.0);
        INFERNAL = tier("infernal", 9.0, 4.0);
        VOIDBOUND = tier("voidbound", 11.0, 5.0);
        SINGULARITY = tier("singularity", 14.0, 7.0);
        BUILDER.pop();

        BUILDER.comment("Multipliers of the supplementary modules.").push("modules");
        MINING_SPEED_MULTIPLIER = BUILDER.defineInRange("mining_speed_multiplier", 1.35, 0.0, 100.0);
        DAMAGE_MULTIPLIER = BUILDER.defineInRange("damage_multiplier", 1.30, 0.0, 100.0);
        BUILDER.pop();

        BUILDER.comment("Supplementary slots of each tool type. If a tool already holds more modules than it has slots,",
                "the surplus modules stay on it but have no effect until they are removed.").push("slots");
        PICKAXE_SLOTS = slots("pickaxe", 1);
        AXE_SLOTS = slots("axe", 2);
        SHOVEL_SLOTS = slots("shovel", 1);
        HOE_SLOTS = slots("hoe", 1);
        TERRABREAKER_SLOTS = slots("terrabreaker", 1);
        DAGGER_SLOTS = slots("dagger", 1);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private ToolsConfig() {}

    public static double hardnessMultiplier() {
        return read(HARDNESS_MULTIPLIER);
    }

    public static double hardnessOffset() {
        return read(HARDNESS_OFFSET);
    }

    public static boolean backstabEnabled() {
        return read(BACKSTAB_ENABLED);
    }

    public static float miningSpeedMultiplier() {
        return read(MINING_SPEED_MULTIPLIER).floatValue();
    }

    public static float damageMultiplier() {
        return read(DAMAGE_MULTIPLIER).floatValue();
    }

    public static int pickaxeSlots() {
        return read(PICKAXE_SLOTS);
    }

    public static int axeSlots() {
        return read(AXE_SLOTS);
    }

    public static int shovelSlots() {
        return read(SHOVEL_SLOTS);
    }

    public static int hoeSlots() {
        return read(HOE_SLOTS);
    }

    public static int terrabreakerSlots() {
        return read(TERRABREAKER_SLOTS);
    }

    public static int daggerSlots() {
        return read(DAGGER_SLOTS);
    }

    private static TierStats tier(String name, double speed, double damage) {
        BUILDER.push(name);
        TierStats stats = new TierStats(
                BUILDER.defineInRange("mining_speed", speed, 1.0, 1000.0),
                BUILDER.defineInRange("attack_damage_bonus", damage, 0.0, 1000.0));
        BUILDER.pop();
        return stats;
    }

    private static ModConfigSpec.IntValue slots(String name, int count) {
        return BUILDER.defineInRange(name, count, 0, 16);
    }

    private static <T> T read(ModConfigSpec.ConfigValue<T> value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
