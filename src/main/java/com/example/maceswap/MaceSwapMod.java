package com.example.maceswap;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.ActionResult;

/**
 * Mod de cliente (Fabric, Minecraft 1.21.11, mappings Yarn).
 * Si atacas a una entidad con una espada en la mano, cambia al mazo
 * de tu hotbar (prefiere el que tenga Brecha) justo antes del golpe.
 * Un par de ticks despues vuelve a la espada.
 */
public class MaceSwapMod implements ClientModInitializer {

    private int slotToReturn = -1;
    private int ticksToReturn = 0;

    @Override
    public void onInitializeClient() {

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClient()) return ActionResult.PASS;

            PlayerInventory inv = player.getInventory();

            // Solo si tengo una espada en la mano
            if (!player.getMainHandStack().isIn(ItemTags.SWORDS)) return ActionResult.PASS;

            // Buscar mazo en la hotbar: prioridad al que tenga Brecha (Breach)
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
            if (maceSlot == -1) return ActionResult.PASS; // no hay mazo

            slotToReturn = inv.getSelectedSlot();
            ticksToReturn = 2;
            inv.setSelectedSlot(maceSlot);

            return ActionResult.PASS; // el golpe sigue, ahora con el mazo
        });

        // Volver a la espada despues del golpe
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (slotToReturn == -1 || client.player == null) return;
            if (--ticksToReturn <= 0) {
                client.player.getInventory().setSelectedSlot(slotToReturn);
                slotToReturn = -1;
            }
        });
    }
}
