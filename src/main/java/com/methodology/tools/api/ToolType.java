package com.methodology.tools.api;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntSupplier;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * Describes what kind of tool a modular tool is: the blocks it mines, its abilities, attack speed and
 * supplementary slots. A tool type never influences attack damage; that comes from the {@link HeadTier}
 * and the installed {@link SupplementaryModule}s only.
 *
 * <p>Instances are created with {@link #builder()} and registered in {@link MethodologyRegistries#TOOL_TYPE_KEY}.
 * The display name uses the translation key {@code tool_type.<namespace>.<path>}.
 */
public final class ToolType {
    private final List<TagKey<Block>> mineableTags;
    private final Set<ItemAbility> abilities;
    private final float attackSpeed;
    private final float minimumMiningSpeed;
    private final boolean areaMining;
    private final boolean silkMode;
    private final boolean tillRequiresSneak;
    private final boolean backstab;
    private final IntSupplier slots;

    private ToolType(Builder builder) {
        this.mineableTags = builder.mineableTags;
        this.abilities = Set.copyOf(builder.abilities);
        this.attackSpeed = builder.attackSpeed;
        this.minimumMiningSpeed = builder.minimumMiningSpeed;
        this.areaMining = builder.areaMining;
        this.silkMode = builder.silkMode;
        this.tillRequiresSneak = builder.tillRequiresSneak;
        this.backstab = builder.backstab;
        this.slots = builder.slots;
    }

    /** @return a new builder with no mineable tags, no abilities and no supplementary slots */
    public static Builder builder() {
        return new Builder();
    }

    /** @return the block tags this type mines efficiently */
    public List<TagKey<Block>> mineableTags() {
        return mineableTags;
    }

    /**
     * @param state the block to test
     * @return whether the block is in one of the {@link #mineableTags()}
     */
    public boolean isEffectiveOn(BlockState state) {
        for (TagKey<Block> tag : mineableTags) {
            if (state.is(tag)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param ability the ability to test
     * @return whether tools of this type support the ability
     */
    public boolean canPerform(ItemAbility ability) {
        return abilities.contains(ability);
    }

    /** @return the attack speed modifier, relative to the player's base of 4.0 (for example -2.8) */
    public float attackSpeed() {
        return attackSpeed;
    }

    /** @return the lowest speed at which any head mines this type's effective blocks; 0 for no minimum */
    public float minimumMiningSpeed() {
        return minimumMiningSpeed;
    }

    /** @return whether the 3x3 mining mode is available */
    public boolean supportsAreaMining() {
        return areaMining;
    }

    /** @return whether the built-in Silk Touch mode is available */
    public boolean supportsSilkMode() {
        return silkMode;
    }

    /** @return whether tilling only happens while sneaking, leaving plain use for the other abilities */
    public boolean tillRequiresSneak() {
        return tillRequiresSneak;
    }

    /** @return whether attacks from behind deal bonus damage */
    public boolean hasBackstab() {
        return backstab;
    }

    /** @return the number of supplementary modules a tool of this type can hold, never negative */
    public int slots() {
        return Math.max(0, slots.getAsInt());
    }

    /** @return the registry ID of this type */
    public ResourceLocation id() {
        return Objects.requireNonNull(MethodologyRegistries.TOOL_TYPES.getKey(this), "Unregistered tool type");
    }

    /** @return the item tag listing the supplementary modules this type accepts */
    public TagKey<Item> allowedModules() {
        return MethodologyTags.allowedFor(id());
    }

    /** @return the translated name of this type */
    public MutableComponent displayName() {
        return Component.translatable(Util.makeDescriptionId("tool_type", id()));
    }

    /** Builder for {@link ToolType}. */
    public static final class Builder {
        private List<TagKey<Block>> mineableTags = List.of();
        private final Set<ItemAbility> abilities = new HashSet<>();
        private float attackSpeed = -3.0F;
        private float minimumMiningSpeed;
        private boolean areaMining;
        private boolean silkMode;
        private boolean tillRequiresSneak;
        private boolean backstab;
        private IntSupplier slots = () -> 0;

        private Builder() {}

        /**
         * @param tags block tags this type mines efficiently
         * @return this builder
         */
        @SafeVarargs
        public final Builder mineable(TagKey<Block>... tags) {
            this.mineableTags = List.of(tags);
            return this;
        }

        /**
         * Adds supported abilities. Can be called repeatedly, for example with the default sets in
         * {@link net.neoforged.neoforge.common.ItemAbilities}.
         *
         * @param abilities abilities to add
         * @return this builder
         */
        public Builder abilities(Set<ItemAbility> abilities) {
            this.abilities.addAll(abilities);
            return this;
        }

        /**
         * @param attackSpeed attack speed modifier relative to the player's base of 4.0
         * @return this builder
         */
        public Builder attackSpeed(float attackSpeed) {
            this.attackSpeed = attackSpeed;
            return this;
        }

        /**
         * Guarantees a minimum mining speed on effective blocks, whatever head is installed.
         *
         * @param speed the minimum speed
         * @return this builder
         */
        public Builder minimumMiningSpeed(float speed) {
            this.minimumMiningSpeed = speed;
            return this;
        }

        /**
         * Enables 3x3 mining, and 3x3 tilling if the type can till.
         *
         * @return this builder
         */
        public Builder areaMining() {
            this.areaMining = true;
            return this;
        }

        /**
         * Enables the built-in Silk Touch mode.
         *
         * @return this builder
         */
        public Builder silkMode() {
            this.silkMode = true;
            return this;
        }

        /**
         * Makes tilling require sneaking, so that it does not conflict with flattening.
         *
         * @return this builder
         */
        public Builder tillRequiresSneak() {
            this.tillRequiresSneak = true;
            return this;
        }

        /**
         * Enables bonus damage when hitting a mob from behind.
         *
         * @return this builder
         */
        public Builder backstab() {
            this.backstab = true;
            return this;
        }

        /**
         * @param slots fixed number of supplementary slots
         * @return this builder
         */
        public Builder slots(int slots) {
            return slots(() -> slots);
        }

        /**
         * @param slots supplies the number of supplementary slots, for example from a config
         * @return this builder
         */
        public Builder slots(IntSupplier slots) {
            this.slots = slots;
            return this;
        }

        /** @return the finished tool type */
        public ToolType build() {
            return new ToolType(this);
        }
    }
}
