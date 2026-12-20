package com.methodology.tools.logic;

import com.methodology.tools.api.HeadTier;
import com.methodology.tools.api.SupplementaryModule;
import com.methodology.tools.item.ModularToolItem;
import java.util.Optional;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.state.BlockState;

/** The only place where tool stats are computed. Everything is derived from the stack's components on demand. */
public final class ToolStatsCalculator {
    /** Damage of every tool before the head bonus. It is also the player's own base attack damage. */
    public static final float BASE_DAMAGE = 1.0F;
    /** The player's base attack speed, which the tool type's modifier is relative to. */
    private static final float BASE_ATTACK_SPEED = 4.0F;
    private static final float HAND_SPEED = 1.0F;

    private ToolStatsCalculator() {}

    /** Mining speed on a specific block: the full speed if the tool is effective on it, otherwise hand speed. */
    public static float miningSpeed(ItemStack stack, BlockState state) {
        return isEffective(stack, state) ? miningSpeed(stack) : HAND_SPEED;
    }

    /** Mining speed on blocks the tool is effective on. */
    public static float miningSpeed(ItemStack stack) {
        Optional<HeadTier> head = ModuleSlotHelper.head(stack);
        if (head.isEmpty() || !(stack.getItem() instanceof ModularToolItem tool)) {
            return HAND_SPEED;
        }
        float speed = Math.max(head.get().getSpeed(), tool.toolType().minimumMiningSpeed());
        for (SupplementaryModule module : ModuleSlotHelper.activeModules(stack)) {
            speed = module.modifyMiningSpeed(stack, speed);
        }
        return speed;
    }

    /** Total attack damage as shown to the player. */
    public static float attackDamage(ItemStack stack) {
        Optional<HeadTier> head = ModuleSlotHelper.head(stack);
        if (head.isEmpty()) {
            return BASE_DAMAGE;
        }
        float damage = BASE_DAMAGE + head.get().getAttackDamageBonus();
        for (SupplementaryModule module : ModuleSlotHelper.activeModules(stack)) {
            damage = module.modifyAttackDamage(stack, damage);
        }
        return damage;
    }

    /** Attacks per second. */
    public static float attackSpeed(ItemStack stack) {
        if (!(stack.getItem() instanceof ModularToolItem tool)) {
            return BASE_ATTACK_SPEED;
        }
        float speed = BASE_ATTACK_SPEED + tool.toolType().attackSpeed();
        for (SupplementaryModule module : ModuleSlotHelper.activeModules(stack)) {
            speed = module.modifyAttackSpeed(stack, speed);
        }
        return speed;
    }

    /** Whether the tool has a head and the block is in its type's mineable tags. */
    public static boolean isEffective(ItemStack stack, BlockState state) {
        return stack.getItem() instanceof ModularToolItem tool
                && tool.toolType().isEffectiveOn(state)
                && ModuleSlotHelper.head(stack).isPresent();
    }

    /** Whether the tool is effective on the block and its head tier is high enough to harvest it. */
    public static boolean isCorrectForDrops(ItemStack stack, BlockState state) {
        return isEffective(stack, state)
                && !state.is(ModuleSlotHelper.head(stack).orElseThrow().getIncorrectBlocksForDrops());
    }

    public static ItemAttributeModifiers attributeModifiers(ItemStack stack) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                        attackDamage(stack) - BASE_DAMAGE, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                        attackSpeed(stack) - BASE_ATTACK_SPEED, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }
}
