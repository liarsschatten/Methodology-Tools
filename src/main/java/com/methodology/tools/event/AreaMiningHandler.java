package com.methodology.tools.event;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.item.MiningMode;
import com.methodology.tools.item.ModularToolItem;
import com.methodology.tools.logic.AreaMiningHelper;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = MethodologyTools.MOD_ID)
public final class AreaMiningHandler {
    /** Players whose extra blocks are being broken right now. Only touched on the server thread. */
    private static final Set<UUID> ACTIVE = new HashSet<>();

    private AreaMiningHandler() {}

    /** Runs last, so that the area is left alone if a protection mod cancels breaking the center block. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (ModularToolItem.miningMode(tool) != MiningMode.AREA || !ACTIVE.add(player.getUUID())) {
            return;
        }
        try {
            BlockPos center = event.getPos();
            for (BlockPos pos : AreaMiningHelper.extraBlocks(level, tool, center, AreaMiningHelper.hitFace(player, center))) {
                if (level.mayInteract(player, pos)) {
                    player.gameMode.destroyBlock(pos);
                }
            }
        } finally {
            ACTIVE.remove(player.getUUID());
        }
    }
}
