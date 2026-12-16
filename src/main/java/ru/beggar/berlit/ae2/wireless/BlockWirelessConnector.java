package ru.beggar.berlit.ae2.wireless;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import ru.beggar.berlit.Berlit;

/** One of the three wireless connector tiers (64, 256 or 512 channels). */
public class BlockWirelessConnector extends BlockWirelessEndpoint {

    public static final String[] IDS = { "wireless_connector_64", "wireless_connector_256", "wireless_connector_512" };

    private final int tier;

    public BlockWirelessConnector(int tier) {
        this.tier = Math.max(0, Math.min(IDS.length - 1, tier));
        this.setBlockName("berlit." + IDS[this.tier]);
        this.setBlockTextureName("berlit:" + IDS[this.tier]);
    }

    public int getTier() {
        return this.tier;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityWirelessConnector(this.tier);
    }

    @Override
    protected void openClientGui(int x, int y, int z) {
        Berlit.proxy.openWirelessConnectorGui(x, y, z, this.tier);
    }
}
