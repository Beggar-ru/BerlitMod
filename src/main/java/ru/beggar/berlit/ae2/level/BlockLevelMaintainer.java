package ru.beggar.berlit.ae2.level;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import ru.beggar.berlit.Berlit;

/** ME level maintainer block. */
public class BlockLevelMaintainer extends BlockContainer {

    public BlockLevelMaintainer() {
        super(Material.iron);
        this.setHardness(5.0F);
        this.setResistance(10.0F);
        this.setStepSound(soundTypeMetal);
        this.setBlockName("berlit.level_maintainer");
        this.setBlockTextureName("berlit:level_maintainer");
        this.setCreativeTab(Berlit.TAB);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityLevelMaintainer();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (world.isRemote) {
            Berlit.proxy.openLevelMaintainerGui(x, y, z);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote) {
            final TileEntity tile = world.getTileEntity(x, y, z);
            if (tile instanceof TileEntityLevelMaintainer) {
                ((TileEntityLevelMaintainer) tile).cancelAllCrafting();
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
