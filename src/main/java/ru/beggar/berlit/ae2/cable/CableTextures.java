package ru.beggar.berlit.ae2.cable;

import net.minecraft.util.IIcon;
import net.minecraftforge.client.event.TextureStitchEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Block-atlas icons for the Berlit cables. They are registered through the texture stitch event so they
 * can be rendered by the cable part renderer (the item icons live in the item atlas).
 */
@SideOnly(Side.CLIENT)
public final class CableTextures {

    private static final String[] REGULAR_TIERS = { "64", "128", "256" };
    private static final String[] TRUNK_TIERS = { "1024", "2048", "4096" };

    private static final IIcon[] SMART = new IIcon[3];
    private static final IIcon[] DENSE = new IIcon[3];
    private static final IIcon[] CHANNELS_FIRST = new IIcon[5];
    private static final IIcon[] CHANNELS_SECOND = new IIcon[5];

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        if (event.map.getTextureType() != 0) return;

        for (int tier = 0; tier < 3; tier++) {
            SMART[tier] = event.map.registerIcon("berlit:cable_regular_" + REGULAR_TIERS[tier]);
            DENSE[tier] = event.map.registerIcon("berlit:cable_trunk_" + TRUNK_TIERS[tier]);
        }
        for (int i = 0; i < 5; i++) {
            CHANNELS_FIRST[i] = event.map.registerIcon("berlit:cable_channels_0" + i);
            CHANNELS_SECOND[i] = event.map.registerIcon("berlit:cable_channels_1" + i);
        }
    }

    /** Base texture of a 64/128/256 cable (also used for the arms of the corresponding trunk). */
    public static IIcon smart(int tier) {
        return SMART[Math.max(0, Math.min(2, tier))];
    }

    /** Body texture of a 1024/2048/4096 trunk. */
    public static IIcon dense(int tier) {
        return DENSE[Math.max(0, Math.min(2, tier))];
    }

    /**
     * Channel overlay icon. Up to eight stripes are drawn in two interleaved layers; the first layer
     * shows stripes 1-4 and the second layer shows stripes 5-8.
     */
    public static IIcon channel(int stripes, boolean secondLayer) {
        int count = Math.max(0, Math.min(4, stripes));
        return secondLayer ? CHANNELS_SECOND[count] : CHANNELS_FIRST[count];
    }
}
