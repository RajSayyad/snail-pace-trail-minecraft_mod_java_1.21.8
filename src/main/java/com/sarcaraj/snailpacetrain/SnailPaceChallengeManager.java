
package com.sarcaraj.snailpacetrain;

import net.minecraft.server.network.ServerPlayerEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.text.Text;


public class SnailPaceChallengeManager {
    // For custom death message reason
    private static final Map<UUID, String> lastDeathReason = new HashMap<>();
    public static final Map<ServerPlayerEntity, PlayerChallengeState> playerStates = new HashMap<>();

    public static PlayerChallengeState getState(ServerPlayerEntity player) {
        return playerStates.computeIfAbsent(player, p -> new PlayerChallengeState());
    }

    public static void failChallenge(ServerPlayerEntity player, String reason) {
        lastDeathReason.put(player.getUuid(), reason);
        net.minecraft.registry.RegistryKey<net.minecraft.entity.damage.DamageType> key = net.minecraft.registry.RegistryKey.of(
            net.minecraft.registry.RegistryKeys.DAMAGE_TYPE,
            net.minecraft.util.Identifier.of("snail-pace-trail", "challenge")
        );
        net.minecraft.entity.damage.DamageSource source = player.getWorld().getDamageSources().create(key, player);
        player.damage((net.minecraft.server.world.ServerWorld)player.getWorld(), source, Float.MAX_VALUE);
    }

    // Called by mixin to get and clear the last death reason
    public static String getAndClearLastDeathReason(ServerPlayerEntity player) {
        return lastDeathReason.remove(player.getUuid());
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
