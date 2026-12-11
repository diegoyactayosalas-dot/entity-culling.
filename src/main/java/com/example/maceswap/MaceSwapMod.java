package com.example.maceswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.EntityHitResult;

public class MaceSwapMod implements ClientModInitializer {

    private int slotToReturn = -1;
    private int ticksToReturn = 0;

    @Override
    public void onInitializeClient() {

        ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
            if (client.player == null || clickCount <= 0) return false;

            if (!(client.crosshairTarget instanceof EntityHitResult)) return false;

            PlayerInventory inv = player.getInventory();
            ItemStack inHand = player.getMainHandStack();

            if (slotToReturn != -1 && inHand.isOf(Items.MACE)) {
                ticksToReturn = 3;
                return false;
            }

            if (!inHand.isIn(ItemTags.SWORDS)) return false;

            int breachSlot = -1;
            int anyMaceSlot = -1;
            for (int i = 0; i < 9; i++) {
                ItemStack s = inv.getStack(i);
                if (!s.isOf(Items.MACE)) continue;
                if (anyMaceSlot == -1) anyMaceSlot = i;

                ItemEnchantmentsComponent enchants = s.getEnchantments();
                boolean hasBreach = enchants.getEnchantments().stream()
                        .anyMatch(e -> e.matchesKey(Enchantments.BREACH));
                if (hasBreach) {
                    breachSlot = i;
                    break;
                }
            }

            int maceSlot = breachSlot != -1 ? breachSlot : anyMaceSlot;
            if (maceSlot == -1) return false;

            slotToReturn = inv.getSelectedSlot();
            ticksToReturn = 3;
            inv.setSelectedSlot(maceSlot);

            if (client.getNetworkHandler() != null) {
                client.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(maceSlot));
            }

            return false;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (slotToReturn == -1 || client.player == null) return;
            if (--ticksToReturn <= 0) {
                client.player.getInventory().setSelectedSlot(slotToReturn);
                slotToReturn = -1;
            }
        });
    }
}
