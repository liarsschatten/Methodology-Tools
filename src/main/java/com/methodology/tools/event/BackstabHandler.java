package com.methodology.tools.event;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.config.ToolsConfig;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.logic.ModuleSlotHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = MethodologyTools.MOD_ID)
public final class BackstabHandler {
    private static final float BACKSTAB_MULTIPLIER = 1.25F;
    /** Cosine of the largest angle between the mob's look and the attack direction that counts as behind (60 degrees). */
    private static final double BEHIND_COSINE = 0.5;

    private BackstabHandler() {}

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (!ToolsConfig.backstabEnabled() || !(event.getEntity() instanceof Mob target)
                || !(source.is(DamageTypeTags.IS_PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK))
                || !(source.getDirectEntity() instanceof LivingEntity attacker)) {
            return;
        }
        ItemStack weapon = attacker.getWeaponItem();
        if (weapon.getItem() instanceof ModularToolItem tool && tool.toolType().hasBackstab()
                && ModuleSlotHelper.head(weapon).isPresent() && isBehind(attacker, target)) {
            event.setAmount(event.getAmount() * BACKSTAB_MULTIPLIER);
        }
    }

    /** The attacker is behind if the mob looks in roughly the direction the attack travels. Height is ignored. */
    private static boolean isBehind(Entity attacker, LivingEntity target) {
        Vec3 look = Vec3.directionFromRotation(0.0F, target.getYHeadRot());
        Vec3 attack = target.position().subtract(attacker.position()).multiply(1.0, 0.0, 1.0).normalize();
        return look.dot(attack) > BEHIND_COSINE;
    }
}
