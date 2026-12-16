package ru.beggar.berlit.ae2.wireless;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import ru.beggar.berlit.Berlit;

/** Shared block behaviour for the wireless connectors and the wireless hub. */
public abstract class BlockWirelessEndpoint extends BlockContainer {

    protected BlockWirelessEndpoint() {
        super(Material.iron);
        this.setHardness(5.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypeMetal);
        this.setCreativeTab(Berlit.TAB);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        final ItemStack held = player.getHeldItem();
        if (held != null && held.getItem() instanceof ItemWirelessLinker) {
            // The linker handles selection and pairing in ItemWirelessLinker.onItemUse.
            return true;
        }
        if (world.isRemote) {
            this.openClientGui(x, y, z);
        }
        return true;
    }

    protected abstract void openClientGui(int x, int y, int z);

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote) {
            final TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityWirelessConnector) {
                WirelessLinkManager.onConnectorBroken((TileEntityWirelessConnector) tile);
            } else if (tile instanceof TileEntityWirelessHub) {
                WirelessLinkManager.onHubBroken((TileEntityWirelessHub) tile);
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
