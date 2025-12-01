// Disabled: This mixin targets a method that does not exist in 1.21.8
// package com.sarcaraj.snailpacetrain.mixin;
//
// import com.sarcaraj.snailpacetrain.SnailPaceChallengeManager;
// import net.minecraft.text.Text;
// import net.minecraft.entity.player.PlayerEntity;
// import net.minecraft.server.network.ServerPlayerEntity;
// import net.minecraft.util.Hand;
// import net.minecraft.world.World;
// import org.spongepowered.asm.mixin.Mixin;
// import org.spongepowered.asm.mixin.injection.At;
// import org.spongepowered.asm.mixin.injection.Inject;
// import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//
// @Mixin(PlayerEntity.class)
// public abstract class SnailPaceSwingMixin {
//     @Inject(method = "swingHand", at = @At("HEAD"), cancellable = true)
//     private void onSwingHand(Hand hand, CallbackInfoReturnable<Boolean> cir) {
//         if (!((Object)this instanceof ServerPlayerEntity)) return;
//         ServerPlayerEntity player = (ServerPlayerEntity)(Object)this;
//         World world = player.getWorld();
//         long time = world.getTime();
//         SnailPaceChallengeManager.PlayerChallengeState state = SnailPaceChallengeManager.getState(player);
//         if (time < state.swingCooldownEnd) {
//             player.sendMessage(Text.literal("Rest your arm for 2s!"), true);
//             cir.setReturnValue(false);
//             return;
//         }
//         state.swings++;
//         if (state.swings >= 5) {
//             state.swingCooldownEnd = time + 40; // 2s cooldown
//             state.swings = 0;
//             player.sendMessage(Text.literal("You must rest your arm for 2s!"), true);
//         }
//     }
// }
