package ru.beggar.berlit.client;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.armor.ArmorSet;
import ru.beggar.berlit.armor.ArmorSettings;

/** Client-side mirror of the full-set X-ray toggle, read by the block-render mixin. */
@SideOnly(Side.CLIENT)
public final class ArmorClientState {

    private static boolean xray;

    private ArmorClientState() {}

    public static void refresh(EntityPlayer player) {
        ItemStack chest = ArmorSet.chest(player);
        xray = ArmorSet.isFullSet(player) && ArmorSettings.getBoolean(chest, ArmorSettings.XRAY, false);
    }

    public static boolean isXrayActive() {
        return xray;
    }

    /**
     * X-ray keeps ores, liquids, chests, tile-entity machines and portals visible and hides the
     * opaque terrain around them. Vanilla and modded ores are found by their registry name.
     */
    public static boolean shouldHide(Block block) {
        if (!xray || block == null) return false;
        if (block.getMaterial() == null || block.getMaterial()
            .isLiquid()) return false;

        String name = null;
        try {
            name = Block.blockRegistry.getNameForObject(block);
        } catch (Throwable ignored) {
            // Fall through to the class name below.
        }
        if (name == null) name = block.getClass()
            .getName();
        name = name.toLowerCase();

        if (name.contains("ore") || name.contains("chest")
            || name.contains("spawner")
            || name.contains("portal")
            || name.contains("lava")
            || name.contains("water")
            || name.contains("glass")
            || name.contains("torch")
            || name.contains("machine")
            || name.contains("tank")
            || name.contains("pipe")
            || name.contains("controller")) {
            return false;
        }
        if (block instanceof BlockContainer) return false;
        return true;
    }
}
