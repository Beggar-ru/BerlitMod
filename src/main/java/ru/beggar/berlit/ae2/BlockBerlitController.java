package ru.beggar.berlit.ae2;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import appeng.block.networking.BlockController;
import appeng.client.render.BlockRenderInfo;
import appeng.client.render.blocks.RenderBlockController;
import appeng.client.texture.FlippableIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.Berlit;
import ru.beggar.berlit.client.render.RenderBlockControllerBerlit;

/**
 * Berlit ME Controller. It reuses AE2's controller block/tile behaviour and renderer logic, but its
 * grid is recognised by the channel mixins, its frame may grow to 10x10x10, and the whole multiblock
 * is drawn with the Berlit retexture set.
 */
public class BlockBerlitController extends BlockController {

    public static IIcon iconBase;
    public static IIcon iconColumn;
    public static IIcon iconColumnPowered;
    public static IIcon iconColumnConflict;
    public static IIcon iconColumnLights;
    public static IIcon iconPowered;
    public static IIcon iconConflict;
    public static IIcon iconLights;
    public static IIcon iconInsideA;
    public static IIcon iconInsideB;

    public BlockBerlitController() {
        super();
        setTileEntity(TileEntityBerlitController.class);
        setBlockName("berlit.me_controller");
        setCreativeTab(Berlit.TAB);
        setHardness(6.0F);
        setResistance(20.0F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    protected RenderBlockController getRenderer() {
        return new RenderBlockControllerBerlit();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        iconBase = register.registerIcon("berlit:block_controller");
        iconColumn = register.registerIcon("berlit:block_controller_column");
        iconColumnPowered = register.registerIcon("berlit:block_controller_column_powered");
        iconColumnConflict = register.registerIcon("berlit:block_controller_column_conflict");
        iconColumnLights = register.registerIcon("berlit:block_controller_column_lights");
        iconPowered = register.registerIcon("berlit:block_controller_powered");
        iconConflict = register.registerIcon("berlit:block_controller_conflict");
        iconLights = register.registerIcon("berlit:block_controller_lights");
        iconInsideA = register.registerIcon("berlit:block_controller_inside_a");
        iconInsideB = register.registerIcon("berlit:block_controller_inside_b");

        BlockRenderInfo info = getRendererInstance();
        info.updateIcons(
            new FlippableIcon(iconBase),
            new FlippableIcon(iconBase),
            new FlippableIcon(iconBase),
            new FlippableIcon(iconBase),
            new FlippableIcon(iconBase),
            new FlippableIcon(iconBase));
    }
}
