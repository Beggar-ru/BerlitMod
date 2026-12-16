package ru.beggar.berlit.ae2.wireless;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.Berlit;

/**
 * Remote used to pair two wireless connectors or a connector with a hub.
 *
 * <p>
 * Right-click the first endpoint, then the second one; the order does not matter. The first
 * selection can be cancelled by clicking the same block again or sneak-right-clicking any endpoint.
 * </p>
 */
public class ItemWirelessLinker extends Item {

    public ItemWirelessLinker() {
        this.setUnlocalizedName("berlit.wireless_linker");
        this.setTextureName("berlit:wireless_linker");
        this.setMaxStackSize(1);
        this.setCreativeTab(Berlit.TAB);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (!(world.getBlock(x, y, z) instanceof BlockWirelessEndpoint)) return false;
        if (!world.isRemote) {
            WirelessLinkManager.handleLink(player, world, x, y, z);
        }
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("tooltip.berlit.wireless_linker.usage"));
        list.add(StatCollector.translateToLocal("tooltip.berlit.wireless_linker.clear"));
    }
}
