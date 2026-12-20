package com.methodology.tools.api;

import java.util.Objects;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * A head tier: mining speed, attack damage, break level, enchantability and fire resistance. Each tier has
 * exactly one head item, which fits every {@link ToolType}.
 *
 * <p>Instances are created with {@link #builder()} and registered in {@link MethodologyRegistries#HEAD_TIER_KEY}.
 * The display name uses the translation key {@code head_tier.<namespace>.<path>}.
 */
public final class HeadTier implements Tier {
    private final DoubleSupplier speed;
    private final DoubleSupplier attackDamageBonus;
    private final TagKey<Block> incorrectBlocks;
    private final int enchantmentValue;
    private final boolean fireResistant;
    private final int color;
    private final Supplier<? extends ItemLike> headItem;

    private HeadTier(Builder builder) {
        this.speed = builder.speed;
        this.attackDamageBonus = builder.attackDamageBonus;
        this.incorrectBlocks = Objects.requireNonNull(builder.incorrectBlocks, "incorrectBlocks");
        this.enchantmentValue = builder.enchantmentValue;
        this.fireResistant = builder.fireResistant;
        this.color = builder.color;
        this.headItem = Objects.requireNonNull(builder.headItem, "headItem");
    }

    /** @return a new builder; {@code incorrectBlocks} and {@code headItem} are mandatory */
    public static Builder builder() {
        return new Builder();
    }

    /** @return 0, because modular tools are unbreakable */
    @Override
    public int getUses() {
        return 0;
    }

    /** @return the base mining speed before module modifiers */
    @Override
    public float getSpeed() {
        return (float) speed.getAsDouble();
    }

    /** @return the attack damage added to the universal base damage of 1.0 */
    @Override
    public float getAttackDamageBonus() {
        return (float) attackDamageBonus.getAsDouble();
    }

    /** @return the tag of blocks this tier cannot harvest */
    @Override
    public TagKey<Block> getIncorrectBlocksForDrops() {
        return incorrectBlocks;
    }

    /** @return the enchantability of tools with this head */
    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    /** @return an empty ingredient, because modular tools never need repairs */
    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.EMPTY;
    }

    /** @return whether tools with this head survive fire and lava as dropped items */
    public boolean isFireResistant() {
        return fireResistant;
    }

    /** @return the RGB tint used for head textures and tooltips */
    public int color() {
        return color;
    }

    /** @return the head module item of this tier */
    public Item headItem() {
        return headItem.get().asItem();
    }

    /** @return the registry ID of this tier */
    public ResourceLocation id() {
        return Objects.requireNonNull(MethodologyRegistries.HEAD_TIERS.getKey(this), "Unregistered head tier");
    }

    /** @return the translated name of this tier, without colour */
    public MutableComponent displayName() {
        return Component.translatable(Util.makeDescriptionId("head_tier", id()));
    }

    /** Builder for {@link HeadTier}. */
    public static final class Builder {
        private DoubleSupplier speed = () -> 1.0;
        private DoubleSupplier attackDamageBonus = () -> 0.0;
        private TagKey<Block> incorrectBlocks;
        private int enchantmentValue = 1;
        private boolean fireResistant;
        private int color = 0xFFFFFF;
        private Supplier<? extends ItemLike> headItem;

        private Builder() {}

        /**
         * @param speed fixed base mining speed
         * @return this builder
         */
        public Builder speed(double speed) {
            return speed(() -> speed);
        }

        /**
         * @param speed supplies the base mining speed, for example from a config
         * @return this builder
         */
        public Builder speed(DoubleSupplier speed) {
            this.speed = speed;
            return this;
        }

        /**
         * @param bonus fixed attack damage bonus
         * @return this builder
         */
        public Builder attackDamageBonus(double bonus) {
            return attackDamageBonus(() -> bonus);
        }

        /**
         * @param bonus supplies the attack damage bonus, for example from a config
         * @return this builder
         */
        public Builder attackDamageBonus(DoubleSupplier bonus) {
            this.attackDamageBonus = bonus;
            return this;
        }

        /**
         * @param tag blocks this tier cannot harvest
         * @return this builder
         */
        public Builder incorrectBlocks(TagKey<Block> tag) {
            this.incorrectBlocks = tag;
            return this;
        }

        /**
         * @param value enchantability
         * @return this builder
         */
        public Builder enchantmentValue(int value) {
            this.enchantmentValue = value;
            return this;
        }

        /**
         * Makes tools with this head immune to fire and lava as dropped items.
         *
         * @return this builder
         */
        public Builder fireResistant() {
            this.fireResistant = true;
            return this;
        }

        /**
         * @param rgb tint for head textures and tooltips, as {@code 0xRRGGBB}
         * @return this builder
         */
        public Builder color(int rgb) {
            this.color = rgb;
            return this;
        }

        /**
         * @param item the head module item, which is handed back when the head is swapped out
         * @return this builder
         */
        public Builder headItem(Supplier<? extends ItemLike> item) {
            this.headItem = item;
            return this;
        }

        /** @return the finished head tier */
        public HeadTier build() {
            return new HeadTier(this);
        }
    }
}
