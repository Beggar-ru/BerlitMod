package ru.beggar.berlit.ae2.cable;

import java.util.EnumSet;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import appeng.api.parts.IPartRenderHelper;
import appeng.block.AEBaseBlock;
import appeng.client.texture.FlippableIcon;
import appeng.client.texture.OffsetIcon;
import appeng.client.texture.TaughtIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Trunk Berlit cable: carries 1024/2048/4096 channels and only connects to controllers and cables. */
public class PartBerlitDenseCable extends PartBerlitCable {

    public PartBerlitDenseCable(ItemStack stack, int tier) {
        super(stack, true, tier);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventory(IPartRenderHelper rh, RenderBlocks renderer) {
        GL11.glTranslated(-0.0, -0.0, 0.3);
        rh.setBounds(4.0f, 4.0f, 2.0f, 12.0f, 12.0f, 14.0f);

        float offU = 0;
        float offV = 9;

        OffsetIcon main = new OffsetIcon(this.smartIcon(), offU, offV);
        OffsetIcon ch1 = new OffsetIcon(this.channelIcon(4, false), offU, offV);
        OffsetIcon ch2 = new OffsetIcon(this.channelIcon(4, true), offU, offV);

        for (ForgeDirection side : EnumSet.of(ForgeDirection.UP, ForgeDirection.DOWN)) {
            rh.renderInventoryFace(main, side, renderer);
            rh.renderInventoryFace(ch1, side, renderer);
            rh.renderInventoryFace(ch2, side, renderer);
        }

        offU = 9;
        offV = 0;
        main = new OffsetIcon(this.smartIcon(), offU, offV);
        ch1 = new OffsetIcon(this.channelIcon(4, false), offU, offV);
        ch2 = new OffsetIcon(this.channelIcon(4, true), offU, offV);

        for (ForgeDirection side : EnumSet.of(ForgeDirection.EAST, ForgeDirection.WEST)) {
            rh.renderInventoryFace(main, side, renderer);
            rh.renderInventoryFace(ch1, side, renderer);
            rh.renderInventoryFace(ch2, side, renderer);
        }

        main = new OffsetIcon(this.smartIcon(), 0, 0);
        ch1 = new OffsetIcon(this.channelIcon(4, false), 0, 0);
        ch2 = new OffsetIcon(this.channelIcon(4, true), 0, 0);

        for (ForgeDirection side : EnumSet.of(ForgeDirection.SOUTH, ForgeDirection.NORTH)) {
            rh.renderInventoryFace(main, side, renderer);
            rh.renderInventoryFace(ch1, side, renderer);
            rh.renderInventoryFace(ch2, side, renderer);
        }

        rh.setTexture(null);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderStatic(int x, int y, int z, IPartRenderHelper rh, RenderBlocks renderer) {
        this.setRenderCache(rh.useSimplifiedRendering(x, y, z, this, this.getRenderCache()));
        rh.setTexture(this.smartIcon());

        final EnumSet<ForgeDirection> sides = this.getConnections()
            .clone();

        boolean hasBuses = false;
        for (ForgeDirection of : this.getConnections()) {
            if (!this.isDenseNeighbor(of)) {
                hasBuses = true;
            }
        }

        if (sides.size() != 2 || !this.nonLinear(sides) || hasBuses) {
            for (ForgeDirection of : this.getConnections()) {
                if (this.isDenseNeighbor(of)) {
                    this.renderDenseConnection(x, y, z, rh, renderer, of);
                } else if (this.isSmartNeighbor(of)) {
                    this.renderSmartConnection(x, y, z, rh, renderer, of);
                } else {
                    this.renderCoveredConnection(x, y, z, rh, renderer, of);
                }
            }

            rh.setTexture(this.denseIcon());
            rh.setBounds(3, 3, 3, 13, 13, 13);
            rh.renderBlock(x, y, z, renderer);
            this.renderChannelOverlay(x, y, z, rh, renderer);
        } else {
            ForgeDirection selectedSide = ForgeDirection.UNKNOWN;
            for (ForgeDirection of : this.getConnections()) {
                selectedSide = of;
                break;
            }

            final int channels = this.getLitStripes();
            final IIcon def = this.smartIcon();
            final IIcon off = new OffsetIcon(def, 0, -12);

            final IIcon firstIcon = new TaughtIcon(this.channelIcon(Math.min(channels, 4), false), -0.2f);
            final IIcon firstOffset = new OffsetIcon(firstIcon, 0, -12);

            final IIcon secondIcon = new TaughtIcon(this.channelIcon(Math.max(0, channels - 4), true), -0.2f);
            final IIcon secondOffset = new OffsetIcon(secondIcon, 0, -12);

            switch (selectedSide) {
                case DOWN:
                case UP:
                    renderer.setRenderBounds(3 / 16.0, 0, 3 / 16.0, 13 / 16.0, 16 / 16.0, 13 / 16.0);
                    rh.setTexture(def, def, off, off, off, off);
                    rh.renderBlockCurrentBounds(x, y, z, renderer);

                    renderer.uvRotateTop = 0;
                    renderer.uvRotateBottom = 0;
                    renderer.uvRotateSouth = 3;
                    renderer.uvRotateEast = 3;

                    Tessellator.instance.setBrightness(15 << 20 | 15 << 4);
                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(firstIcon, firstIcon, firstOffset, firstOffset, firstOffset, firstOffset);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(secondIcon, secondIcon, secondOffset, secondOffset, secondOffset, secondOffset);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);
                    break;
                case EAST:
                case WEST:
                    rh.setTexture(off, off, off, off, def, def);
                    renderer.uvRotateEast = 2;
                    renderer.uvRotateWest = 1;
                    renderer.uvRotateBottom = 2;
                    renderer.uvRotateTop = 1;
                    renderer.uvRotateSouth = 0;
                    renderer.uvRotateNorth = 0;

                    final AEBaseBlock blk = (AEBaseBlock) rh.getBlock();
                    final FlippableIcon ico = blk.getRendererInstance()
                        .getTexture(ForgeDirection.EAST);
                    ico.setFlip(false, true);

                    renderer.setRenderBounds(0, 3 / 16.0, 3 / 16.0, 16 / 16.0, 13 / 16.0, 13 / 16.0);
                    rh.renderBlockCurrentBounds(x, y, z, renderer);

                    Tessellator.instance.setBrightness(15 << 20 | 15 << 4);

                    final FlippableIcon fpA = new FlippableIcon(firstIcon);
                    final FlippableIcon fpB = new FlippableIcon(secondIcon);
                    fpA.setFlip(true, false);
                    fpB.setFlip(true, false);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(firstOffset, firstOffset, firstOffset, firstOffset, firstIcon, fpA);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(secondOffset, secondOffset, secondOffset, secondOffset, secondIcon, fpB);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);
                    break;
                case NORTH:
                case SOUTH:
                    rh.setTexture(off, off, def, def, off, off);
                    renderer.uvRotateTop = 3;
                    renderer.uvRotateBottom = 3;
                    renderer.uvRotateNorth = 1;
                    renderer.uvRotateSouth = 2;
                    renderer.uvRotateWest = 1;
                    renderer.setRenderBounds(3 / 16.0, 3 / 16.0, 0, 13 / 16.0, 13 / 16.0, 16 / 16.0);
                    rh.renderBlockCurrentBounds(x, y, z, renderer);

                    Tessellator.instance.setBrightness(15 << 20 | 15 << 4);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(firstOffset, firstOffset, firstIcon, firstIcon, firstOffset, firstOffset);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(secondOffset, secondOffset, secondIcon, secondIcon, secondOffset, secondOffset);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);
                    break;
                default:
                    break;
            }
        }

        this.resetRotations(renderer);
        rh.setFacesToRender(EnumSet.allOf(ForgeDirection.class));
        rh.setTexture(null);
    }
}
