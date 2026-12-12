package com.benbenlaw.core.event;

import com.benbenlaw.core.Core;
import com.benbenlaw.core.config.CoreStartupConfig;
import com.benbenlaw.core.util.CoreTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = Core.MOD_ID)
public class ClimbableBlockEvent {


    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        Vec3 movement = player.getDeltaMovement();

        if (!player.horizontalCollision && movement.y >= 0) return;
        if (!isTouchingClimbable(player)) return;

        boolean isSneaking = player.isShiftKeyDown();

        //Up
        if (player.horizontalCollision) {
            if (!isSneaking) { // Only climb if not sneaking
                Vec3 climbVec = new Vec3(movement.x, CoreStartupConfig.climbableBlockSpeed.get(), movement.z);
                player.setDeltaMovement(climbVec.scale(0.96));
            } else {
                player.setDeltaMovement(new Vec3(movement.x, 0, movement.z));
            }
        }
        //Down
        else {
            if (!isSneaking) { // Only slow fall if not sneaking
                player.setDeltaMovement(new Vec3(movement.x, -CoreStartupConfig.climbableBlockSpeed.get(), movement.z));
            }
            //Shift Held, Stop
            else {
                player.setDeltaMovement(new Vec3(movement.x, 0, movement.z));
            }
            player.resetFallDistance();
        }
    }

    private static boolean isTouchingClimbable(Player player) {
        Level level = player.level();
        BlockPos playerPos = player.blockPosition();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos adjacentPos = playerPos.relative(direction);

            // Reading a block in an unloaded chunk would stall the server thread until it loads
            if (level.getChunkSource().getChunkNow(adjacentPos.getX() >> 4, adjacentPos.getZ() >> 4) == null) continue;

            BlockState blockState = level.getBlockState(adjacentPos);
            if (blockState.is(CoreTags.Blocks.CLIMBABLE_BLOCKS) &&
                    blockState.isFaceSturdy(level, adjacentPos, direction.getOpposite())) {
                return true;
            }
        }
        return false;
    }
}
