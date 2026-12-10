package ru.beggar.berlit.armor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.FoodStats;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

/** All server/client behaviour of the Berlit infinity armour. */
public class ArmorAbilityHandler {

    private static final UUID RUN_SPEED_ID = UUID.fromString("b39d8b1e-3b6d-4f1a-9f8f-6f6e2c1a7d41");
    private static final Set<UUID> PHASING = new HashSet<UUID>();
    private static final Set<UUID> FLIGHT_GRANTED = new HashSet<UUID>();
    private static final Set<UUID> NIGHT_VISION_GRANTED = new HashSet<UUID>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player == null) return;
        EntityPlayer player = event.player;
        World world = player.worldObj;
        if (world == null) return;

        updateFlight(player);
        updatePhase(player);
        updateHelmet(player);
        updateLegs(player);
    }

    private void updateHelmet(EntityPlayer player) {
        ItemStack helmet = ArmorSet.helmet(player);
        boolean hasHelmet = ArmorSet.hasHelmet(player);
        UUID id = player.getUniqueID();
        boolean nightVision = hasHelmet && ArmorSettings.getBoolean(helmet, ArmorSettings.NIGHT_VISION, true);
        boolean foodRegen = hasHelmet && ArmorSettings.getBoolean(helmet, ArmorSettings.FOOD_REGEN, true);
        boolean hazmat = hasHelmet && ArmorSettings.getBoolean(helmet, ArmorSettings.HAZMAT, true);
        boolean radiation = hasHelmet && ArmorSettings.getBoolean(helmet, ArmorSettings.RADIATION_GUARD, true);

        if (!player.worldObj.isRemote) {
            if (nightVision) {
                NIGHT_VISION_GRANTED.add(id);
                PotionEffect effect = player.getActivePotionEffect(Potion.nightVision);
                if (effect == null || effect.getDuration() < 220) {
                    player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 300, 0, true));
                }
            } else if (NIGHT_VISION_GRANTED.remove(id)) {
                player.removePotionEffect(Potion.nightVision.id);
            }

            if (foodRegen && player.ticksExisted % 10 == 0) {
                FoodStats food = player.getFoodStats();
                if (food.getFoodLevel() < 20) food.addStats(1, 1.0F);
            }

            if (hazmat || radiation) HbmCompat.cleanse(player, hazmat, radiation);
        }
    }

    private void updateLegs(EntityPlayer player) {
        ItemStack legs = ArmorSet.legs(player);
        boolean hasLegs = ArmorSet.hasLegs(player);
        int runLevel = hasLegs ? ArmorSettings.getLevel(legs, ArmorSettings.RUN_SPEED) : 0;

        if (!player.worldObj.isRemote) {
            IAttributeInstance attribute = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            AttributeModifier current = attribute.getModifier(RUN_SPEED_ID);
            if (runLevel == 0) {
                if (current != null) attribute.removeModifier(current);
            } else if (current == null || current.getAmount() != runLevel) {
                if (current != null) attribute.removeModifier(current);
                attribute.applyModifier(new AttributeModifier(RUN_SPEED_ID, "Berlit run speed", runLevel, 2));
            }
        }

        if (hasLegs && ArmorSettings.getBoolean(legs, ArmorSettings.FIRE_GUARD, true) && player.isBurning()) {
            player.extinguish();
        }
    }

    private void updateFlight(EntityPlayer player) {
        ItemStack chest = ArmorSet.chest(player);
        UUID id = player.getUniqueID();
        boolean flight = ArmorSet.hasChest(player) && ArmorSettings.getBoolean(chest, ArmorSettings.FLIGHT, true);
        boolean granted = FLIGHT_GRANTED.contains(id);

        if (flight) {
            player.capabilities.allowFlying = true;
            player.capabilities.setFlySpeed(0.05F * (1 + ArmorSettings.getLevel(chest, ArmorSettings.FLIGHT_SPEED)));
            FLIGHT_GRANTED.add(id);
        } else if (granted && !player.capabilities.isCreativeMode) {
            player.capabilities.allowFlying = false;
            player.capabilities.isFlying = false;
            FLIGHT_GRANTED.remove(id);
        }
    }

    private void updatePhase(EntityPlayer player) {
        UUID id = player.getUniqueID();
        ItemStack chest = ArmorSet.chest(player);
        boolean wanted = ArmorSet.isFullSet(player) && ArmorSettings.getBoolean(chest, ArmorSettings.PHASE, false)
            && player.isSneaking();

        if (wanted) {
            player.noClip = true;
            PHASING.add(id);
        } else if (PHASING.remove(id)) {
            player.noClip = false;
            unstuck(player);
        }
    }

    private void unstuck(EntityPlayer player) {
        if (player.worldObj == null) return;
        for (int i = 0; i < 8 && insideBlock(player); i++) {
            player.setPosition(player.posX, player.posY + 1.0D, player.posZ);
        }
    }

    private boolean insideBlock(EntityPlayer player) {
        AxisAlignedBB box = player.boundingBox;
        int minX = (int) Math.floor(box.minX + 0.001D);
        int maxX = (int) Math.floor(box.maxX - 0.001D);
        int minY = (int) Math.floor(box.minY + 0.001D);
        int maxY = (int) Math.floor(box.maxY - 0.001D);
        int minZ = (int) Math.floor(box.minZ + 0.001D);
        int maxZ = (int) Math.floor(box.maxZ - 0.001D);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (player.worldObj.getBlock(x, y, z)
                        .getMaterial()
                        .isSolid()) return true;
                }
            }
        }
        return false;
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        DamageSource source = event.source;

        if (ArmorSet.isFullSet(player)) {
            event.setCanceled(true);
            return;
        }

        ItemStack helmet = ArmorSet.helmet(player);
        if (ArmorSet.hasHelmet(player)) {
            boolean hazmat = ArmorSettings.getBoolean(helmet, ArmorSettings.HAZMAT, true);
            boolean radiation = ArmorSettings.getBoolean(helmet, ArmorSettings.RADIATION_GUARD, true);
            if (radiation && HbmCompat.isRadiation(source) || hazmat && HbmCompat.isHazard(source)) {
                event.setCanceled(true);
                return;
            }
        }

        ItemStack legs = ArmorSet.legs(player);
        if (ArmorSet.hasLegs(player) && ArmorSettings.getBoolean(legs, ArmorSettings.FIRE_GUARD, true)
            && HbmCompat.isFire(source)) {
            event.setCanceled(true);
            return;
        }

        ItemStack boots = ArmorSet.boots(player);
        if (ArmorSet.hasBoots(player) && ArmorSettings.getBoolean(boots, ArmorSettings.FALL_GUARD, true)
            && HbmCompat.isFall(source)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.entityLiving instanceof EntityPlayer && ArmorSet.isFullSet((EntityPlayer) event.entityLiving)) {
            event.setCanceled(true);
            event.ammount = 0.0F;
        }
    }

    /** Safety net for /kill and mods that reach onDeath without firing LivingAttackEvent. */
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (ArmorSet.isFullSet(player)) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth());
        }
    }

    @SubscribeEvent
    public void onLivingJump(LivingJumpEvent event) {
        if (!(event.entityLiving instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        if (!player.worldObj.isRemote || !ArmorSet.hasBoots(player)) return;
        int level = ArmorSettings.getLevel(ArmorSet.boots(player), ArmorSettings.JUMP_BOOST);
        if (level > 0) player.motionY += 0.1D * level;
    }

    @SubscribeEvent
    public void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.player.getUniqueID();
        PHASING.remove(id);
        FLIGHT_GRANTED.remove(id);
        NIGHT_VISION_GRANTED.remove(id);
        event.player.noClip = false;
    }
}
