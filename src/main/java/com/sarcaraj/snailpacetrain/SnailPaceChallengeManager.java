package com.sarcaraj.snailpacetrain;

import net.minecraft.server.network.ServerPlayerEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.text.Text;

public class SnailPaceChallengeManager {
    public static final Map<ServerPlayerEntity, PlayerChallengeState> playerStates = new HashMap<>();

    public static PlayerChallengeState getState(ServerPlayerEntity player) {
        return playerStates.computeIfAbsent(player, p -> new PlayerChallengeState());
    }

    public static void failChallenge(ServerPlayerEntity player, String reason) {
        net.minecraft.entity.damage.DamageSource source = player.getWorld().getDamageSources().generic();
        player.damage((net.minecraft.server.world.ServerWorld)player.getWorld(), source, Float.MAX_VALUE);
    }

    public static class PlayerChallengeState {
        public long spawnTime = 0;
        public boolean hasSpawned = false;
        public long lastWalkTime = 0;
        public boolean isResting = false;
        public long restEndTime = 0;
        public int swings = 0;
        public long swingCooldownEnd = 0;
        // For freezing player during rest
        public double freezeX = 0;
        public double freezeY = 0;
        public double freezeZ = 0;
    }
}
