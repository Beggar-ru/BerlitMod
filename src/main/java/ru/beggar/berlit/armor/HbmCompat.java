package ru.beggar.berlit.armor;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;

/**
 * HBM's Nuclear Tech compatibility without a hard dependency. HBM reports radiation, gas, poison and
 * vapour damage through its own damage sources and potion effects, so the helmet filters them by
 * damage type/class name and removes matching effects.
 */
public final class HbmCompat {

    private static final String[] RADIATION_WORDS = { "radiation", "irradiat", "rads", "rad_" };
    private static final String[] HAZARD_WORDS = { "gas", "vapor", "vapour", "poison", "toxic", "chemical",
        "contamination", "nerve", "blister", "corrosive", "acid", "hbm" };

    private HbmCompat() {}

    public static boolean isRadiation(DamageSource source) {
        return source != null && contains(source, RADIATION_WORDS);
    }

    public static boolean isHazard(DamageSource source) {
        if (source == null) return false;
        if (source.isMagicDamage()) return true;
        return contains(source, HAZARD_WORDS);
    }

    public static boolean isFire(DamageSource source) {
        if (source == null) return false;
        if (source == DamageSource.onFire || source == DamageSource.inFire || source == DamageSource.lava) return true;
        String type = source.damageType == null ? "" : source.damageType.toLowerCase();
        return type.contains("fire") || type.contains("lava");
    }

    public static boolean isFall(DamageSource source) {
        return source == DamageSource.fall || source != null && "fall".equals(source.damageType);
    }

    /** Removes only effects that look like HBM hazards; vanilla poison is included for the helmet. */
    public static void cleanse(EntityPlayer player, boolean hazmat, boolean radiation) {
        if (player == null || !hazmat && !radiation) return;
        List<PotionEffect> effects = new ArrayList<PotionEffect>(player.getActivePotionEffects());
        for (PotionEffect effect : effects) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) continue;
            String name = potion.getName() == null ? ""
                : potion.getName()
                    .toLowerCase();
            boolean rad = contains(name, RADIATION_WORDS);
            boolean hazard = contains(name, HAZARD_WORDS) || effect.getPotionID() == Potion.poison.id;
            if (radiation && rad || hazmat && hazard) {
                player.removePotionEffect(effect.getPotionID());
            }
        }
    }

    private static boolean contains(DamageSource source, String[] words) {
        String type = source.damageType == null ? "" : source.damageType;
        String all = (type + " "
            + source.getClass()
                .getName()).toLowerCase();
        return contains(all, words);
    }

    private static boolean contains(String value, String[] words) {
        if (value == null) return false;
        for (String word : words) {
            if (value.contains(word)) return true;
        }
        return false;
    }
}
