package ru.beggar.berlit.ae2.wireless;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import ru.beggar.berlit.Berlit;

/** Central wireless hub block. */
public class BlockWirelessHub extends BlockWirelessEndpoint {

    public BlockWirelessHub() {
        this.setBlockName("berlit.wireless_hub");
        this.setBlockTextureName("berlit:wireless_hub");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityWirelessHub();
    }

    @Override
    protected void openClientGui(int x, int y, int z) {
        Berlit.proxy.openWirelessHubGui(x, y, z);
    }
}
