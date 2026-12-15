package ru.beggar.berlit.ae2.cable;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import appeng.api.AEApi;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.Berlit;

/**
 * Item for the six Berlit ME cables.
 *
 * <p>
 * Metadata 0-2 are the regular cables (64/128/256 channels), metadata 3-5 are trunk cables
 * (1024/2048/4096 channels).
 * </p>
 */
public class ItemBerlitCable extends Item implements IPartItem {

    public static final String[] NAMES = { "cable_regular_64", "cable_regular_128", "cable_regular_256",
        "cable_trunk_1024", "cable_trunk_2048", "cable_trunk_4096" };

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemBerlitCable() {
        this.setUnlocalizedName("berlit.cable");
        this.setMaxStackSize(64);
        this.setHasSubtypes(true);
        this.setCreativeTab(Berlit.TAB);
    }

    public static int capacityForMeta(int meta) {
        final int clamped = Math.max(0, Math.min(5, meta));
        final boolean trunk = clamped >= 3;
        final int tier = clamped % 3;
        return trunk ? 1024 << tier : 64 << tier;
    }

    @Override
    public IPart createPartFromItemStack(ItemStack stack) {
        final int meta = stack.getItemDamage();
        if (meta >= 0 && meta <= 2) {
            return new PartBerlitSmartCable(stack, meta);
        }
        if (meta >= 3 && meta <= 5) {
            return new PartBerlitDenseCable(stack, meta - 3);
        }
        return null;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        return AEApi.instance()
            .partHelper()
            .placeBus(stack, x, y, z, side, player, world);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.icons = new IIcon[NAMES.length];
        for (int i = 0; i < NAMES.length; i++) {
            this.icons[i] = register.registerIcon("berlit:" + NAMES[i]);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        if (this.icons == null) return null;
        return this.icons[Math.max(0, Math.min(this.icons.length - 1, damage))];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        final int meta = Math.max(0, Math.min(NAMES.length - 1, stack.getItemDamage()));
        return "item.berlit." + NAMES[meta];
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocal(this.getUnlocalizedName(stack) + ".name");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < NAMES.length; i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(
            StatCollector
                .translateToLocalFormatted("tooltip.berlit.cable.capacity", capacityForMeta(stack.getItemDamage())));
        if (stack.getItemDamage() >= 3) {
            list.add(StatCollector.translateToLocal("tooltip.berlit.cable.trunk"));
        }
    }
}
