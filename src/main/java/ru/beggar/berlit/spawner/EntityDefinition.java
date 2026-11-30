package ru.beggar.berlit.spawner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;

public class EntityDefinition {

    private final String id;
    private final String displayName;
    private final int baseInterval;
    private final EntityTier tier;
    private final List<EntityDrop> drops = new ArrayList<EntityDrop>();

    /**
     * Backwards-compatible constructor for custom entities. Built-in definitions pass their tier
     * explicitly; a custom entity without one is treated as hostile so it gets the amber card.
     */
    public EntityDefinition(String id, String displayName, int baseInterval) {
        this(id, displayName, baseInterval, EntityTier.HOSTILE);
    }

    public EntityDefinition(String id, String displayName, int baseInterval, EntityTier tier) {
        this.id = id;
        this.displayName = displayName;
        this.baseInterval = Math.max(20, baseInterval);
        this.tier = tier == null ? EntityTier.HOSTILE : tier;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getBaseInterval() {
        return baseInterval;
    }

    public EntityTier getTier() {
        return tier;
    }

    public void addDrop(EntityDrop drop) {
        drops.add(drop);
    }

    public boolean removeDrop(ItemStack stack) {
        for (int i = 0; i < drops.size(); i++) {
            if (drops.get(i)
                .matches(stack)) {
                drops.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<EntityDrop> getDrops() {
        return Collections.unmodifiableList(drops);
    }
}
