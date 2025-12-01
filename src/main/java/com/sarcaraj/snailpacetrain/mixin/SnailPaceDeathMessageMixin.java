package com.sarcaraj.snailpacetrain.mixin;

import com.sarcaraj.snailpacetrain.SnailPaceChallengeManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSource.class)
public abstract class SnailPaceDeathMessageMixin {
    @Inject(method = "getDeathMessage", at = @At("HEAD"), cancellable = true)
    private void onGetDeathMessage(LivingEntity entity, CallbackInfoReturnable<Text> cir) {
        if (entity instanceof ServerPlayerEntity player) {
            String translationKey = ((DamageSource)(Object)this).getType().msgId();
            if ("challenge".equals(translationKey)) {
                String reason = SnailPaceChallengeManager.getAndClearLastDeathReason(player);
                if (reason != null && !reason.isEmpty()) {
                    cir.setReturnValue(Text.translatable("death.attack.challenge.reason", entity.getDisplayName(), reason));
                } else {
                    cir.setReturnValue(Text.translatable("death.attack.challenge", entity.getDisplayName()));
                }

            }
        }
    }
}
