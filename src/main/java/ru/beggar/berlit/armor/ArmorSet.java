package ru.beggar.berlit.armor;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import ru.beggar.berlit.Berlit;

/** Helpers for finding the Berlit infinity armour pieces on a player. */
public final class ArmorSet {

    /** Armour inventory indexes, matching {@code InventoryPlayer.armorInventory}. */
    public static final int BOOTS = 0;
    public static final int LEGS = 1;
    public static final int CHEST = 2;
    public static final int HELMET = 3;

    private ArmorSet() {}

    public static ItemStack get(EntityPlayer player, int armorIndex) {
        if (player == null || player.inventory == null || player.inventory.armorInventory == null) return null;
        if (armorIndex < 0 || armorIndex >= player.inventory.armorInventory.length) return null;
        return player.inventory.armorInventory[armorIndex];
    }

    public static ItemStack helmet(EntityPlayer player) {
        return get(player, HELMET);
    }

    public static ItemStack chest(EntityPlayer player) {
        return get(player, CHEST);
    }

    public static ItemStack legs(EntityPlayer player) {
        return get(player, LEGS);
    }

    public static ItemStack boots(EntityPlayer player) {
        return get(player, BOOTS);
    }

    public static boolean hasHelmet(EntityPlayer player) {
        return is(helmet(player), Berlit.infinityHelmet);
    }

    public static boolean hasChest(EntityPlayer player) {
        return is(chest(player), Berlit.infinityChest);
    }

    public static boolean hasLegs(EntityPlayer player) {
        return is(legs(player), Berlit.infinityLegs);
    }

    public static boolean hasBoots(EntityPlayer player) {
        return is(boots(player), Berlit.infinityBoots);
    }

    public static boolean isFullSet(EntityPlayer player) {
        return hasHelmet(player) && hasChest(player) && hasLegs(player) && hasBoots(player);
    }

    public static boolean hasAnyPiece(EntityPlayer player) {
        return hasHelmet(player) || hasChest(player) || hasLegs(player) || hasBoots(player);
    }

    private static boolean is(ItemStack stack, Item item) {
        return stack != null && item != null && stack.getItem() == item;
    }
}
