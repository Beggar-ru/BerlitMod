package ru.beggar.berlit.armor;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Per-stack settings for the Berlit infinity armour. Every piece keeps its own compound, so the
 * settings travel with the item through the inventory, NBT and the network. Full-set settings live on
 * the chestplate.
 */
public final class ArmorSettings {

    public static final String TAG = "BerlitArmor";

    public static final String NIGHT_VISION = "NightVision";
    public static final String FOOD_REGEN = "FoodRegen";
    public static final String HAZMAT = "Hazmat";
    public static final String RADIATION_GUARD = "RadiationGuard";

    public static final String FLIGHT = "Flight";
    public static final String FLIGHT_SPEED = "FlightSpeed";
    public static final String VERTICAL_SPEED = "VerticalSpeed";

    public static final String RUN_SPEED = "RunSpeed";
    public static final String FIRE_GUARD = "FireGuard";

    public static final String JUMP_BOOST = "JumpBoost";
    public static final String FALL_GUARD = "FallGuard";

    public static final String XRAY = "Xray";
    public static final String PHASE = "Phase";

    public static final int MAX_LEVEL = 6;

    private static final String[] BOOLEAN_KEYS = { NIGHT_VISION, FOOD_REGEN, HAZMAT, RADIATION_GUARD, FLIGHT,
        FIRE_GUARD, FALL_GUARD, XRAY, PHASE };
    private static final String[] LEVEL_KEYS = { FLIGHT_SPEED, VERTICAL_SPEED, RUN_SPEED, JUMP_BOOST };

    private ArmorSettings() {}

    public static boolean getBoolean(ItemStack stack, String key, boolean fallback) {
        NBTTagCompound tag = getTag(stack, false);
        if (tag == null || !tag.hasKey(key)) return fallback;
        return tag.getBoolean(key);
    }

    public static int getLevel(ItemStack stack, String key) {
        NBTTagCompound tag = getTag(stack, false);
        if (tag == null || !tag.hasKey(key)) return 0;
        return clampLevel(tag.getInteger(key));
    }

    public static void setBoolean(ItemStack stack, String key, boolean value) {
        if (stack == null) return;
        getTag(stack, true).setBoolean(key, value);
    }

    public static void setLevel(ItemStack stack, String key, int value) {
        if (stack == null) return;
        getTag(stack, true).setInteger(key, clampLevel(value));
    }

    public static void setValue(ItemStack stack, String key, int value) {
        if (isBooleanKey(key)) {
            setBoolean(stack, key, value != 0);
        } else if (isLevelKey(key)) {
            setLevel(stack, key, value);
        }
    }

    public static int getValue(ItemStack stack, String key) {
        if (isBooleanKey(key)) return getBoolean(stack, key, getDefaultBoolean(key)) ? 1 : 0;
        if (isLevelKey(key)) return getLevel(stack, key);
        return 0;
    }

    public static boolean getDefaultBoolean(String key) {
        if (XRAY.equals(key) || PHASE.equals(key)) return false;
        return true;
    }

    public static boolean isBooleanKey(String key) {
        for (String candidate : BOOLEAN_KEYS) {
            if (candidate.equals(key)) return true;
        }
        return false;
    }

    public static boolean isLevelKey(String key) {
        for (String candidate : LEVEL_KEYS) {
            if (candidate.equals(key)) return true;
        }
        return false;
    }

    public static boolean isKnownKey(String key) {
        return isBooleanKey(key) || isLevelKey(key);
    }

    public static int clampLevel(int value) {
        return Math.max(0, Math.min(MAX_LEVEL, value));
    }

    private static NBTTagCompound getTag(ItemStack stack, boolean create) {
        if (stack == null) return null;
        NBTTagCompound root = stack.getTagCompound();
        if (root == null) {
            if (!create) return null;
            root = new NBTTagCompound();
            stack.setTagCompound(root);
        }
        if (!root.hasKey(TAG)) {
            if (!create) return null;
            root.setTag(TAG, new NBTTagCompound());
        }
        return root.getCompoundTag(TAG);
    }
}
