
package com.sarcaraj.snailpacetrain.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.sarcaraj.snailpacetrain.SnailPaceChallengeManager;
import net.minecraft.text.Text;

@Mixin(ServerPlayerEntity.class)
public abstract class SnailPacePlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;
        World world = player.getWorld();
        BlockPos pos = player.getBlockPos();
        BlockState state = world.getBlockState(pos.down());
        long time = world.getTime();

        SnailPaceChallengeManager.PlayerChallengeState stateObj = SnailPaceChallengeManager.getState(player);
        if (!stateObj.hasSpawned) {
            stateObj.spawnTime = time;
            stateObj.hasSpawned = true;
        }
        boolean immune = (time - stateObj.spawnTime) < 200;

        if (!immune) {
            if (state.isOf(Blocks.GRASS_BLOCK)) {
                SnailPaceChallengeManager.failChallenge(player, "Touched grass block!");
            }
            if (state.isOf(Blocks.WATER)) {
                SnailPaceChallengeManager.failChallenge(player, "Touched water!");
            }
        }
        // Walk/rest cycle: 10s walk, 3s rest, and block sprinting
        boolean isMoving = false;
        boolean usedInput = false;
        // Always block sprinting every tick
        if (player.isSprinting()) {
            player.setSprinting(false);
            player.sendMessage(Text.literal("Sprinting is disabled!"), true);
        }
        // Store freeze position at start of rest
        if (stateObj.isResting && stateObj.restEndTime - time == 60) {
            // Save position at start of rest
            stateObj.freezeX = player.getX();
            stateObj.freezeY = player.getY();
            stateObj.freezeZ = player.getZ();
        }
        try {
            Object input = player.getClass().getField("input").get(player);
            if (input != null) {
                float forward = input.getClass().getField("movementForward").getFloat(input);
                float sideways = input.getClass().getField("movementSideways").getFloat(input);
                isMoving = (forward != 0 || sideways != 0);
                usedInput = true;
                if (stateObj.isResting) {
                    input.getClass().getField("movementForward").setFloat(input, 0);
                    input.getClass().getField("movementSideways").setFloat(input, 0);
                    // Freeze player in place
                    player.setVelocity(0, 0, 0);
                    player.teleport(
                        (net.minecraft.server.world.ServerWorld)player.getWorld(),
                        stateObj.freezeX, stateObj.freezeY, stateObj.freezeZ,
                        java.util.Collections.emptySet(),
                        player.getYaw(), player.getPitch(),
                        false
                    );
                    if (isMoving) {
                        player.sendMessage(Text.literal("You must rest for 3 seconds! (input)"), true);
                    }
                }
            }
        } catch (Exception ignored) {}
        // Fallback: use velocity if input is not available
        if (!usedInput) {
            if (player.getVelocity().lengthSquared() > 0.001) {
                isMoving = true;
            }
            if (stateObj.isResting && isMoving) {
                player.sendMessage(Text.literal("You must rest for 3 seconds! (velocity)"), true);
                player.setVelocity(0, 0, 0);
                player.teleport(
                    (net.minecraft.server.world.ServerWorld)player.getWorld(),
                    stateObj.freezeX, stateObj.freezeY, stateObj.freezeZ,
                    java.util.Collections.emptySet(),
                    player.getYaw(), player.getPitch(),
                    false
                );
            }
        }
        if (!stateObj.isResting) {
            if (isMoving) {
                if (stateObj.lastWalkTime == 0) stateObj.lastWalkTime = time;
                if (time - stateObj.lastWalkTime > 200) { // 10s walk
                    stateObj.isResting = true;
                    stateObj.restEndTime = time + 60; // 3s rest
                    // Save freeze position
                    stateObj.freezeX = player.getX();
                    stateObj.freezeY = player.getY();
                    stateObj.freezeZ = player.getZ();
                    player.sendMessage(Text.literal("You must rest for 3 seconds! (timer)"), true);
                }
            } else {
                stateObj.lastWalkTime = 0;
            }
        } else {
            if (time >= stateObj.restEndTime) {
                stateObj.isResting = false;
                stateObj.lastWalkTime = 0;
                player.sendMessage(Text.literal("You can walk again!"), true);
            }
        }
    }
}
