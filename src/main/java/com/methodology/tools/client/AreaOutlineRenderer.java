package com.methodology.tools.client;

import com.methodology.tools.MethodologyTools;
import com.methodology.tools.logic.AreaMiningHelper;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

/** Outlines every extra block that would break in 3x3 mode. Vanilla still draws the center block's outline. */
@EventBusSubscriber(modid = MethodologyTools.MOD_ID, value = Dist.CLIENT)
public final class AreaOutlineRenderer {
    private static final float ALPHA = 0.4F;

    private AreaOutlineRenderer() {}

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event) {
        LocalPlayer player = Minecraft.getInstance().player;
        ClientLevel level = Minecraft.getInstance().level;
        if (player == null || level == null) {
            return;
        }
        BlockHitResult hit = event.getTarget();
        List<BlockPos> positions =
                AreaMiningHelper.extraBlocks(level, player.getMainHandItem(), hit.getBlockPos(), hit.getDirection());
        if (positions.isEmpty()) {
            return;
        }
        VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        Vec3 camera = event.getCamera().getPosition();
        CollisionContext context = CollisionContext.of(player);
        for (BlockPos pos : positions) {
            if (level.getWorldBorder().isWithinBounds(pos)) {
                LevelRenderer.renderVoxelShape(event.getPoseStack(), buffer, level.getBlockState(pos).getShape(level, pos, context),
                        pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z, 0.0F, 0.0F, 0.0F, ALPHA, true);
            }
        }
    }
}
