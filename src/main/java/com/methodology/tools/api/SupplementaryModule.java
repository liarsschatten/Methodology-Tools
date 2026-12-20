package com.methodology.tools.api;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.BlockState;

/**
 * An optional add-on for a modular tool. Subclasses override only the hooks they need; every default
 * returns its input unchanged or does nothing. Modules are applied in installation order, so each hook
 * receives the value produced by the previously installed module.
 *
 * <p>Register instances in {@link MethodologyRegistries#SUPPLEMENTARY_MODULE_KEY} and add the module's item to
 * the {@link MethodologyTags#allowedFor(ResourceLocation) allowed_for} tags of the tool types that accept it.
 * The display name uses the translation key {@code supplementary_module.<namespace>.<path>}.
 */
public class SupplementaryModule {
    private final Supplier<? extends ItemLike> moduleItem;

    /**
     * @param moduleItem the item that installs this module, and that is handed back on removal
     */
    public SupplementaryModule(Supplier<? extends ItemLike> moduleItem) {
        this.moduleItem = Objects.requireNonNull(moduleItem, "moduleItem");
    }

    /**
     * Modifies the mining speed on blocks the tool is effective on.
     *
     * @param tool  the tool, which must not be changed
     * @param speed the current speed
     * @return the new speed
     */
    public float modifyMiningSpeed(ItemStack tool, float speed) {
        return speed;
    }

    /**
     * Modifies the total attack damage, including the base damage of 1.0.
     *
     * @param tool   the tool, which must not be changed
     * @param damage the current damage
     * @return the new damage
     */
    public float modifyAttackDamage(ItemStack tool, float damage) {
        return damage;
    }

    /**
     * Modifies the attack speed.
     *
     * @param tool             the tool, which must not be changed
     * @param attacksPerSecond the current speed as attacks per second (4.0 plus the tool type's modifier)
     * @return the new number of attacks per second
     */
    public float modifyAttackSpeed(ItemStack tool, float attacksPerSecond) {
        return attacksPerSecond;
    }

    /**
     * Called on the server for each block broken with the tool, including every extra block of a 3x3 area.
     *
     * @param tool  the tool
     * @param level the level
     * @param state the block that was broken
     * @param pos   its position
     * @param miner the entity that broke it
     */
    public void onBlockBroken(ItemStack tool, ServerLevel level, BlockState state, BlockPos pos, LivingEntity miner) {}

    /**
     * Called on the server after a melee hit with the tool dealt damage.
     *
     * @param tool     the tool
     * @param level    the level
     * @param target   the entity that was hit
     * @param attacker the attacking entity
     */
    public void onHit(ItemStack tool, ServerLevel level, LivingEntity target, LivingEntity attacker) {}

    /**
     * Adds lines describing the effect to the module item's tooltip.
     *
     * @param tooltip receives the lines
     */
    public void appendTooltip(Consumer<Component> tooltip) {}

    /** @return the item of this module */
    public final Item moduleItem() {
        return moduleItem.get().asItem();
    }

    /** @return the registry ID of this module */
    public final ResourceLocation id() {
        return Objects.requireNonNull(MethodologyRegistries.SUPPLEMENTARY_MODULES.getKey(this), "Unregistered module");
    }

    /** @return the translated name of this module */
    public MutableComponent displayName() {
        return Component.translatable(Util.makeDescriptionId("supplementary_module", id()));
    }
}
