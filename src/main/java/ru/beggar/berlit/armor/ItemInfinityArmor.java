package ru.beggar.berlit.armor;

import java.util.List;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.EnumHelper;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.Berlit;
import ru.beggar.berlit.client.model.ModelArmorInfinity;

/**
 * One piece of the Berlit infinity armour. The set is a more configurable analogue of Avaritia's
 * infinity armour: every piece has 20 armour points, never takes item damage and exposes its own
 * abilities through the B settings screen.
 */
public class ItemInfinityArmor extends ItemArmor {

    public static final ArmorMaterial MATERIAL = EnumHelper
        .addArmorMaterial("BERLIT_INFINITY", 0, new int[] { 20, 20, 20, 20 }, 30);

    private final String name;

    public ItemInfinityArmor(String name, int armorType) {
        super(MATERIAL, 0, armorType);
        this.name = name;
        setUnlocalizedName("berlit." + name);
        setTextureName("berlit:infinity_armor_" + armorType);
        setMaxStackSize(1);
        setMaxDamage(0);
        setNoRepair();
        setCreativeTab(Berlit.TAB);
    }

    public String getName() {
        return name;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return "berlit:textures/models/infinity_armor.png";
    }

    @Override
    @SideOnly(Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemstack, int armorSlot) {
        return ModelArmorInfinity.getModel(entityLiving, itemstack, armorSlot);
    }

    @Override
    public int getMaxDamage() {
        return 0;
    }

    @Override
    public boolean isDamageable() {
        return false;
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        // Unbreakable: armour never consumes durability.
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return false;
    }

    @Override
    public int getItemEnchantability() {
        return 0;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("item.berlit.infinity_armor.tooltip.set"));
        String key = "item.berlit." + name + ".tooltip";
        String translated = StatCollector.translateToLocal(key);
        if (!translated.equals(key)) list.add(translated);
        list.add(StatCollector.translateToLocal("item.berlit.infinity_armor.tooltip.gui"));
    }
}
