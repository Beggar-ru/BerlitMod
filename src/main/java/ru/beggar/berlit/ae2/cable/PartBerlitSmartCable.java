package ru.beggar.berlit.ae2.cable;

import java.util.EnumSet;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import appeng.api.networking.IGridHost;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.parts.IPartRenderHelper;
import appeng.block.AEBaseBlock;
import appeng.client.texture.FlippableIcon;
import appeng.client.texture.OffsetIcon;
import appeng.client.texture.TaughtIcon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Regular Berlit cable: connects to every grid host, carries 64/128/256 channels. */
public class PartBerlitSmartCable extends PartBerlitCable {

    public PartBerlitSmartCable(ItemStack stack, int tier) {
        super(stack, false, tier);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventory(IPartRenderHelper rh, RenderBlocks renderer) {
        GL11.glTranslated(-0.0, -0.0, 0.3);

        float offU = 0;
        float offV = 9;

        OffsetIcon main = new OffsetIcon(this.smartIcon(), offU, offV);
        OffsetIcon ch1 = new OffsetIcon(this.channelIcon(4, false), offU, offV);
        OffsetIcon ch2 = new OffsetIcon(this.channelIcon(4, true), offU, offV);

        for (ForgeDirection side : EnumSet.of(ForgeDirection.UP, ForgeDirection.DOWN)) {
            rh.setBounds(5.0f, 5.0f, 2.0f, 11.0f, 11.0f, 14.0f);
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
            rh.setBounds(5.0f, 5.0f, 2.0f, 11.0f, 11.0f, 14.0f);
            rh.renderInventoryFace(main, side, renderer);
            rh.renderInventoryFace(ch1, side, renderer);
            rh.renderInventoryFace(ch2, side, renderer);
        }

        main = new OffsetIcon(this.smartIcon(), 0, 0);
        ch1 = new OffsetIcon(this.channelIcon(4, false), 0, 0);
        ch2 = new OffsetIcon(this.channelIcon(4, true), 0, 0);

        for (ForgeDirection side : EnumSet.of(ForgeDirection.SOUTH, ForgeDirection.NORTH)) {
            rh.setBounds(5.0f, 5.0f, 2.0f, 11.0f, 11.0f, 14.0f);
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
        final IPartHost ph = this.getHost();
        for (ForgeDirection of : EnumSet.complementOf(this.getConnections())) {
            if (of == ForgeDirection.UNKNOWN) continue;
            final IPart bp = ph.getPart(of);
            if (bp instanceof IGridHost) {
                sides.add(of);
                hasBuses = true;

                final int len = bp.cableConnectionRenderTo();
                if (len < 8) {
                    switch (of) {
                        case DOWN:
                            rh.setBounds(6, len, 6, 10, 5, 10);
                            break;
                        case EAST:
                            rh.setBounds(11, 6, 6, 16 - len, 10, 10);
                            break;
                        case NORTH:
                            rh.setBounds(6, 6, len, 10, 10, 5);
                            break;
                        case SOUTH:
                            rh.setBounds(6, 6, 11, 10, 10, 16 - len);
                            break;
                        case UP:
                            rh.setBounds(6, 11, 6, 10, 16 - len, 10);
                            break;
                        case WEST:
                            rh.setBounds(len, 6, 6, 5, 10, 10);
                            break;
                        default:
                            continue;
                    }
                    rh.setTexture(this.smartIcon());
                    rh.renderBlock(x, y, z, renderer);
                    this.renderChannelOverlayRotated(x, y, z, rh, renderer, of);
                    rh.setTexture(this.smartIcon());
                }
            }
        }

        if (sides.size() != 2 || !this.nonLinear(sides) || hasBuses) {
            for (ForgeDirection of : this.getConnections()) {
                this.renderSmartConnection(x, y, z, rh, renderer, of);
            }

            rh.setTexture(this.smartIcon());
            rh.setBounds(5, 5, 5, 11, 11, 11);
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

            final IIcon firstTaughtIcon = new TaughtIcon(this.channelIcon(Math.min(channels, 4), false), -0.2f);
            final IIcon firstOffsetIcon = new OffsetIcon(firstTaughtIcon, 0, -12);

            final IIcon secondTaughtIcon = new TaughtIcon(this.channelIcon(Math.max(0, channels - 4), true), -0.2f);
            final IIcon secondOffsetIcon = new OffsetIcon(secondTaughtIcon, 0, -12);

            switch (selectedSide) {
                case DOWN:
                case UP:
                    renderer.setRenderBounds(5 / 16.0, 0, 5 / 16.0, 11 / 16.0, 16 / 16.0, 11 / 16.0);
                    rh.setTexture(def, def, off, off, off, off);
                    rh.renderBlockCurrentBounds(x, y, z, renderer);

                    renderer.uvRotateTop = 0;
                    renderer.uvRotateBottom = 0;
                    renderer.uvRotateSouth = 3;
                    renderer.uvRotateEast = 3;

                    Tessellator.instance.setBrightness(15 << 20 | 15 << 4);
                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(
                        firstTaughtIcon,
                        firstTaughtIcon,
                        firstOffsetIcon,
                        firstOffsetIcon,
                        firstOffsetIcon,
                        firstOffsetIcon);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(
                        secondTaughtIcon,
                        secondTaughtIcon,
                        secondOffsetIcon,
                        secondOffsetIcon,
                        secondOffsetIcon,
                        secondOffsetIcon);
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

                    renderer.setRenderBounds(0, 5 / 16.0, 5 / 16.0, 16 / 16.0, 11 / 16.0, 11 / 16.0);
                    rh.renderBlockCurrentBounds(x, y, z, renderer);

                    Tessellator.instance.setBrightness(15 << 20 | 15 << 4);

                    final FlippableIcon fpA = new FlippableIcon(firstTaughtIcon);
                    final FlippableIcon fpB = new FlippableIcon(secondTaughtIcon);
                    fpA.setFlip(true, false);
                    fpB.setFlip(true, false);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(
                        firstOffsetIcon,
                        firstOffsetIcon,
                        firstOffsetIcon,
                        firstOffsetIcon,
                        firstTaughtIcon,
                        fpA);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(
                        secondOffsetIcon,
                        secondOffsetIcon,
                        secondOffsetIcon,
                        secondOffsetIcon,
                        secondTaughtIcon,
                        fpB);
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
                    renderer.setRenderBounds(5 / 16.0, 5 / 16.0, 0, 11 / 16.0, 11 / 16.0, 16 / 16.0);
                    rh.renderBlockCurrentBounds(x, y, z, renderer);

                    Tessellator.instance.setBrightness(15 << 20 | 15 << 4);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(
                        firstOffsetIcon,
                        firstOffsetIcon,
                        firstTaughtIcon,
                        firstTaughtIcon,
                        firstOffsetIcon,
                        firstOffsetIcon);
                    this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);

                    Tessellator.instance.setColorOpaque_I(0xFFFFFF);
                    rh.setTexture(
                        secondOffsetIcon,
                        secondOffsetIcon,
                        secondTaughtIcon,
                        secondTaughtIcon,
                        secondOffsetIcon,
                        secondOffsetIcon);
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
