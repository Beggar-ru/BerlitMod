package ru.beggar.berlit.spawner;

/**
 * Visual tiers of captured entities. The tier selects the entity card texture and tells the player
 * how dangerous the captured mob is: peaceful Overworld, hostile Overworld, Nether or boss.
 */
public enum EntityTier {

    PEACEFUL(1, "t1"),
    HOSTILE(2, "t2"),
    NETHER(3, "t3"),
    BOSS(4, "t4");

    private final int number;
    private final String suffix;

    EntityTier(int number, String suffix) {
        this.number = number;
        this.suffix = suffix;
    }

    /** 1-based tier number used by CraftTweaker and displayed to the player. */
    public int getNumber() {
        return number;
    }

    /** 0-based array index used by the icon table. */
    public int getIndex() {
        return ordinal();
    }

    /** Full icon name for {@code IIconRegister#registerIcon}. */
    public String getIconName() {
        return "berlit:entity_card_" + suffix;
    }

    public String getTranslationKey() {
        return "berlit.entity_tier." + suffix;
    }

    public static EntityTier byIndex(int index) {
        EntityTier[] tiers = values();
        return tiers[Math.max(0, Math.min(tiers.length - 1, index))];
    }

    /** Returns {@code null} for an unknown number so custom scripts can report a useful error. */
    public static EntityTier byNumber(int number) {
        for (EntityTier tier : values()) {
            if (tier.number == number) return tier;
        }
        return null;
    }
}
