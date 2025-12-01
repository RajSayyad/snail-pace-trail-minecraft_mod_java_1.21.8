package com.sarcaraj.snailpacetrain;

import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;

public class SnailPaceToolHandler {
    public static void register() {
        // Set up tool breakage after 5 uses
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (isTool(stack.getItem())) {
                enforceToolLimit(stack, player);
            }
            return ActionResult.PASS;
        });
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (isTool(stack.getItem())) {
                enforceToolLimit(stack, player);
            }
            return ActionResult.PASS;
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            ItemStack stack = player.getStackInHand(hand);
            if (isTool(stack.getItem())) {
                enforceToolLimit(stack, player);
            }
            return ActionResult.PASS;
        });
    }

    // Helper: Check if item is a tool (expand as needed)
    private static boolean isTool(Item item) {
        // Manual list of tool items (expand as needed)
        return item == Items.WOODEN_SWORD
            || item == Items.STONE_SWORD
            || item == Items.IRON_SWORD
            || item == Items.GOLDEN_SWORD
            || item == Items.DIAMOND_SWORD
            || item == Items.NETHERITE_SWORD
            || item == Items.WOODEN_PICKAXE
            || item == Items.STONE_PICKAXE
            || item == Items.IRON_PICKAXE
            || item == Items.GOLDEN_PICKAXE
            || item == Items.DIAMOND_PICKAXE
            || item == Items.NETHERITE_PICKAXE
            || item == Items.WOODEN_AXE
            || item == Items.STONE_AXE
            || item == Items.IRON_AXE
            || item == Items.GOLDEN_AXE
            || item == Items.DIAMOND_AXE
            || item == Items.NETHERITE_AXE
            || item == Items.WOODEN_SHOVEL
            || item == Items.STONE_SHOVEL
            || item == Items.IRON_SHOVEL
            || item == Items.GOLDEN_SHOVEL
            || item == Items.DIAMOND_SHOVEL
            || item == Items.NETHERITE_SHOVEL
            || item == Items.WOODEN_HOE
            || item == Items.STONE_HOE
            || item == Items.IRON_HOE
            || item == Items.GOLDEN_HOE
            || item == Items.DIAMOND_HOE
            || item == Items.NETHERITE_HOE;
    }

    // Helper: Enforce tool breakage after 5 uses
    private static void enforceToolLimit(ItemStack stack, net.minecraft.entity.player.PlayerEntity player) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        NbtCompound nbt = comp == null ? new NbtCompound() : comp.copyNbt();
        int uses = nbt.getInt("snail_uses").orElse(0);
        uses++;
        nbt.putInt("snail_uses", uses);
        stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
        if (uses >= 5) {
            player.sendMessage(net.minecraft.text.Text.literal("Your tool broke from exhaustion!"), true);
            stack.decrement(1); // Remove the tool
        }
    }
}
