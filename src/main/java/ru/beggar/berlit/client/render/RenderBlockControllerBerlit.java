package ru.beggar.berlit.client.render;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import appeng.block.networking.BlockController;
import appeng.client.render.blocks.RenderBlockController;
import appeng.tile.networking.TileController;
import ru.beggar.berlit.ae2.BlockBerlitController;

/**
 * Copy of AE2's controller renderer with the Berlit texture set. AE2 selects between full-block
 * corner textures and column textures per axis; this renderer keeps that logic and simply swaps the
 * icon set. The animated lights overlays are drawn last with full brightness.
 */
public class RenderBlockControllerBerlit extends RenderBlockController {

    @Override
    public boolean renderInWorld(BlockController blk, IBlockAccess world, int x, int y, int z, RenderBlocks renderer) {
        final boolean xx = getTileEntity(world, x - 1, y, z) instanceof TileController
            && getTileEntity(world, x + 1, y, z) instanceof TileController;
        final boolean yy = getTileEntity(world, x, y - 1, z) instanceof TileController
            && getTileEntity(world, x, y + 1, z) instanceof TileController;
        final boolean zz = getTileEntity(world, x, y, z - 1) instanceof TileController
            && getTileEntity(world, x, y, z + 1) instanceof TileController;

        final int meta = world.getBlockMetadata(x, y, z);
        final boolean hasPower = meta > 0;
        final boolean isConflict = meta == 2;

        IIcon lights = null;

        if (xx && !yy && !zz) {
            if (hasPower) {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(BlockBerlitController.iconColumnPowered);
                lights = isConflict ? BlockBerlitController.iconColumnConflict : BlockBerlitController.iconColumnLights;
            } else {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(BlockBerlitController.iconColumn);
            }

            renderer.uvRotateEast = 1;
            renderer.uvRotateWest = 1;
            renderer.uvRotateTop = 1;
            renderer.uvRotateBottom = 1;
        } else if (!xx && yy && !zz) {
            if (hasPower) {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(BlockBerlitController.iconColumnPowered);
                lights = isConflict ? BlockBerlitController.iconColumnConflict : BlockBerlitController.iconColumnLights;
            } else {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(BlockBerlitController.iconColumn);
            }

            renderer.uvRotateEast = 0;
            renderer.uvRotateNorth = 0;
        } else if (!xx && !yy && zz) {
            if (hasPower) {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(BlockBerlitController.iconColumnPowered);
                lights = isConflict ? BlockBerlitController.iconColumnConflict : BlockBerlitController.iconColumnLights;
            } else {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(BlockBerlitController.iconColumn);
            }

            renderer.uvRotateNorth = 1;
            renderer.uvRotateSouth = 1;
            renderer.uvRotateTop = 0;
        } else if ((xx ? 1 : 0) + (yy ? 1 : 0) + (zz ? 1 : 0) >= 2) {
            final int v = (Math.abs(x) + Math.abs(y) + Math.abs(z)) % 2;

            renderer.uvRotateEast = renderer.uvRotateBottom = renderer.uvRotateNorth = renderer.uvRotateSouth = renderer.uvRotateTop = renderer.uvRotateWest = 0;

            blk.getRendererInstance()
                .setTemporaryRenderIcon(v == 0 ? BlockBerlitController.iconInsideA : BlockBerlitController.iconInsideB);
        } else {
            if (hasPower) {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(BlockBerlitController.iconPowered);
                lights = isConflict ? BlockBerlitController.iconConflict : BlockBerlitController.iconLights;
            } else {
                blk.getRendererInstance()
                    .setTemporaryRenderIcon(null);
            }
        }

        final boolean out = renderer.renderStandardBlock(blk, x, y, z);

        if (lights != null) {
            Tessellator.instance.setColorOpaque_F(1.0F, 1.0F, 1.0F);
            Tessellator.instance.setBrightness(14 << 20 | 14 << 4);
            renderer.renderFaceXNeg(blk, x, y, z, lights);
            renderer.renderFaceXPos(blk, x, y, z, lights);
            renderer.renderFaceYNeg(blk, x, y, z, lights);
            renderer.renderFaceYPos(blk, x, y, z, lights);
            renderer.renderFaceZNeg(blk, x, y, z, lights);
            renderer.renderFaceZPos(blk, x, y, z, lights);
        }

        blk.getRendererInstance()
            .setTemporaryRenderIcon(null);
        renderer.uvRotateEast = renderer.uvRotateBottom = renderer.uvRotateNorth = renderer.uvRotateSouth = renderer.uvRotateTop = renderer.uvRotateWest = 0;
        return out;
    }

    private TileEntity getTileEntity(IBlockAccess world, int x, int y, int z) {
        if (y >= 0) {
            return world.getTileEntity(x, y, z);
        }
        return null;
    }
}
