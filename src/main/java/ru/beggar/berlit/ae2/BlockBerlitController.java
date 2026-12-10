package ru.beggar.berlit.ae2;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;

import appeng.block.networking.BlockController;
import appeng.client.render.BlockRenderInfo;
import appeng.client.texture.FlippableIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.Berlit;

/**
 * Berlit ME Controller. It reuses AE2's controller block/tile behaviour and renderer, but its grid is
 * recognised by the channel mixins and is allowed to grow into a 10x10x10 frame.
 */
public class BlockBerlitController extends BlockController {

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
    public void registerBlockIcons(IIconRegister register) {
        // The base controller texture comes from AE2; the column/lights overlays are ExtraBlockTextures
        // inside RenderBlockController, so the multiblock looks exactly like an AE2 controller.
        IIcon icon = register.registerIcon("appliedenergistics2:BlockController");
        BlockRenderInfo info = getRendererInstance();
        info.updateIcons(
            new FlippableIcon(icon),
            new FlippableIcon(icon),
            new FlippableIcon(icon),
            new FlippableIcon(icon),
            new FlippableIcon(icon),
            new FlippableIcon(icon));
    }
}
