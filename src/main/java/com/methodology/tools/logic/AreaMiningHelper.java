package com.methodology.tools.logic;

import com.methodology.tools.config.ToolsConfig;
import com.methodology.tools.item.MiningMode;
import com.methodology.tools.item.ModularToolItem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;

/** Shared 3x3 logic, used by the server to break blocks and by the client to draw the outline. */
public final class AreaMiningHelper {
    private AreaMiningHelper() {}

    /** The 8 positions around the center in the plane perpendicular to the face. */
    public static List<BlockPos> surrounding(BlockPos center, Direction face) {
        List<BlockPos> positions = new ArrayList<>(8);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a != 0 || b != 0) {
                    positions.add(switch (face.getAxis()) {
                        case X -> center.offset(0, a, b);
                        case Y -> center.offset(a, 0, b);
                        case Z -> center.offset(a, b, 0);
                    });
                }
            }
        }
        return positions;
    }

    /** The extra positions that break along with the center. Empty if the tool is unsuited for the center block. */
    public static List<BlockPos> extraBlocks(Level level, ItemStack tool, BlockPos center, Direction face) {
        BlockState centerState = level.getBlockState(center);
        float centerHardness = centerState.getDestroySpeed(level, center);
        if (ModularToolItem.miningMode(tool) != MiningMode.AREA || !canBreak(tool, centerState, centerHardness)) {
            return List.of();
        }
        double limit = centerHardness * ToolsConfig.hardnessMultiplier() + ToolsConfig.hardnessOffset();
        return surrounding(center, face).stream().filter(pos -> {
            BlockState state = level.getBlockState(pos);
            float hardness = state.getDestroySpeed(level, pos);
            return canBreak(tool, state, hardness) && hardness <= limit;
        }).toList();
    }

    private static boolean canBreak(ItemStack tool, BlockState state, float hardness) {
        return !state.isAir() && hardness >= 0 && ToolStatsCalculator.isCorrectForDrops(tool, state);
    }

    /** Finds the face of the block the player is looking at. */
    public static Direction hitFace(Player player, BlockPos target) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.blockInteractionRange() + 1.0));
        BlockHitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        if (hit.getBlockPos().equals(target)) {
            return hit.getDirection();
        }
        // The view moved between the client's last mining tick and this packet, so aim at the block itself.
        Vec3 toBlock = Vec3.atCenterOf(target).subtract(eye);
        BlockHitResult direct = level.getBlockState(target).getShape(level, target)
                .clip(eye, eye.add(toBlock.scale(2.0)), target);
        return direct != null ? direct.getDirection() : Direction.getNearest(toBlock).getOpposite();
    }

    /** Tills the clicked block and, in 3x3 mode, its horizontal neighbours. The sound plays once. */
    public static InteractionResult till(UseOnContext context) {
        InteractionResult result = Items.IRON_HOE.useOn(context);
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack tool = context.getItemInHand();
        if (!result.consumesAction() || level.isClientSide || player == null
                || ModularToolItem.miningMode(tool) != MiningMode.AREA) {
            return result;
        }
        for (BlockPos pos : surrounding(context.getClickedPos(), Direction.UP)) {
            if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, Direction.UP, tool)) {
                continue;
            }
            UseOnContext extra = new UseOnContext(level, player, context.getHand(), tool,
                    new BlockHitResult(Vec3.atCenterOf(pos).add(0.0, 0.5, 0.0), Direction.UP, pos, false));
            BlockState tilled = level.getBlockState(pos).getToolModifiedState(extra, ItemAbilities.HOE_TILL, false);
            if (tilled != null) {
                level.setBlock(pos, tilled, Block.UPDATE_ALL_IMMEDIATE);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, tilled));
            }
        }
        return result;
    }
}
