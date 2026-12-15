package ru.beggar.berlit.ae2.cable;

import java.io.IOException;
import java.util.EnumSet;

import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import appeng.api.implementations.parts.IPartCable;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.networking.events.MENetworkChannelsChanged;
import appeng.api.networking.events.MENetworkEventSubscribe;
import appeng.api.networking.events.MENetworkPowerStatusChange;
import appeng.api.parts.BusSupport;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartHost;
import appeng.api.parts.IPartRenderHelper;
import appeng.api.util.AECableType;
import appeng.api.util.AEColor;
import appeng.block.AEBaseBlock;
import appeng.client.texture.TaughtIcon;
import appeng.me.GridAccessException;
import appeng.me.GridNode;
import appeng.me.helpers.AENetworkProxy;
import appeng.parts.AEBasePart;
import appeng.util.Platform;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

/**
 * Berlit ME cable part. The regular cable carries 64/128/256 channels and connects to everything; the
 * trunk cable carries 1024/2048/4096 channels and only connects to ME controllers and other cables.
 *
 * <p>
 * The used-channel ratio is shown with eight stripes: the first four come from the 0x layer and the
 * next four from the 1x layer of the AE2 channel textures. One stripe represents 1/8 of the cable's
 * capacity (rounded up, so any used channel shows at least one stripe).
 * </p>
 */
public abstract class PartBerlitCable extends AEBasePart implements IPartCable, IBerlitCable {

    public static final int STRIPE_COUNT = 8;

    protected final boolean trunk;
    protected final int tier;
    protected final int capacity;

    private EnumSet<ForgeDirection> connections = EnumSet.noneOf(ForgeDirection.class);
    private boolean powered = false;
    private int usedChannels = 0;
    private final AENetworkProxy cableProxy;

    protected PartBerlitCable(ItemStack stack, boolean trunk, int tier) {
        super(stack);
        this.trunk = trunk;
        this.tier = Math.max(0, Math.min(2, tier));
        this.capacity = trunk ? 1024 << this.tier : 64 << this.tier;

        // AEBasePart creates its proxy with worldNode = (this instanceof PartCable). Berlit cables
        // implement IPartCable directly, so they need their own world-accessible proxy.
        this.cableProxy = new AENetworkProxy(this, "part", stack, true);
        this.cableProxy.setValidSides(EnumSet.noneOf(ForgeDirection.class));
        this.cableProxy.setFlags(GridFlags.PREFERRED);
        this.cableProxy.setIdlePowerUsage(0.0);
        this.cableProxy.setColor(AEColor.Transparent);
    }

    @Override
    public AENetworkProxy getProxy() {
        return this.cableProxy;
    }

    @Override
    public IGridNode getGridNode(ForgeDirection direction) {
        return this.cableProxy.getNode();
    }

    @Override
    public IGridNode getGridNode() {
        return this.cableProxy.getNode();
    }

    @Override
    public IGridNode getActionableNode() {
        return this.cableProxy.getNode();
    }

    @Override
    public void addToWorld() {
        this.cableProxy.onReady();
    }

    @Override
    public void removeFromWorld() {
        this.cableProxy.invalidate();
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        this.cableProxy.readFromNBT(data);
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        this.cableProxy.writeToNBT(data);
    }

    @Override
    public void onPlacement(EntityPlayer player, ItemStack held, ForgeDirection side) {
        this.cableProxy.setOwner(player);
    }

    @Override
    public int getChannelCapacity() {
        return this.capacity;
    }

    @Override
    public boolean isTrunkCable() {
        return this.trunk;
    }

    @Override
    public void markForUpdate() {
        IPartHost host = this.getHost();
        if (host != null) host.markForUpdate();
    }

    @Override
    public BusSupport supportsBuses() {
        // Only the regular cable can have terminals, buses and panels attached.
        return this.trunk ? BusSupport.DENSE_CABLE : BusSupport.CABLE;
    }

    @Override
    public AEColor getCableColor() {
        return AEColor.Transparent;
    }

    @Override
    public AECableType getCableConnectionType() {
        return this.trunk ? AECableType.DENSE : AECableType.SMART;
    }

    @Override
    public boolean changeColor(AEColor newColor, net.minecraft.entity.player.EntityPlayer who) {
        return false;
    }

    @Override
    public void setValidSides(EnumSet<ForgeDirection> sides) {
        this.getProxy()
            .setValidSides(sides);
    }

    @Override
    public boolean isConnected(ForgeDirection side) {
        return this.connections.contains(side);
    }

    @MENetworkEventSubscribe
    public void channelUpdated(MENetworkChannelsChanged event) {
        this.markForUpdate();
    }

    @MENetworkEventSubscribe
    public void powerRender(MENetworkPowerStatusChange event) {
        this.markForUpdate();
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        // Read the connection shape from the grid node.
        if (Platform.isServer()) {
            IGridNode node = this.getGridNode();
            if (node != null) {
                this.connections = node.getConnectedSides();
            } else {
                this.connections.clear();
            }
        }

        if (!this.trunk) {
            bch.addBox(5.0, 5.0, 5.0, 11.0, 11.0, 11.0);
            for (ForgeDirection of : this.connections) {
                switch (of) {
                    case DOWN:
                        bch.addBox(5.0, 0.0, 5.0, 11.0, 5.0, 11.0);
                        break;
                    case EAST:
                        bch.addBox(11.0, 5.0, 5.0, 16.0, 11.0, 11.0);
                        break;
                    case NORTH:
                        bch.addBox(5.0, 5.0, 0.0, 11.0, 11.0, 5.0);
                        break;
                    case SOUTH:
                        bch.addBox(5.0, 5.0, 11.0, 11.0, 11.0, 16.0);
                        break;
                    case UP:
                        bch.addBox(5.0, 11.0, 5.0, 11.0, 16.0, 11.0);
                        break;
                    case WEST:
                        bch.addBox(0.0, 5.0, 5.0, 5.0, 11.0, 11.0);
                        break;
                    default:
                        break;
                }
            }
            return;
        }

        final boolean noLadder = !bch.isBBCollision();
        final double min = noLadder ? 3.0 : 4.9;
        final double max = noLadder ? 13.0 : 11.1;
        bch.addBox(min, min, min, max, max, max);
        for (ForgeDirection of : this.connections) {
            if (this.isDenseNeighbor(of)) {
                switch (of) {
                    case DOWN:
                        bch.addBox(min, 0.0, min, max, min, max);
                        break;
                    case EAST:
                        bch.addBox(max, min, min, 16.0, max, max);
                        break;
                    case NORTH:
                        bch.addBox(min, min, 0.0, max, max, min);
                        break;
                    case SOUTH:
                        bch.addBox(min, min, max, max, max, 16.0);
                        break;
                    case UP:
                        bch.addBox(min, max, min, max, 16.0, max);
                        break;
                    case WEST:
                        bch.addBox(0.0, min, min, min, max, max);
                        break;
                    default:
                        break;
                }
            } else {
                switch (of) {
                    case DOWN:
                        bch.addBox(5.0, 0.0, 5.0, 11.0, 5.0, 11.0);
                        break;
                    case EAST:
                        bch.addBox(11.0, 5.0, 5.0, 16.0, 11.0, 11.0);
                        break;
                    case NORTH:
                        bch.addBox(5.0, 5.0, 0.0, 11.0, 11.0, 5.0);
                        break;
                    case SOUTH:
                        bch.addBox(5.0, 5.0, 11.0, 11.0, 11.0, 16.0);
                        break;
                    case UP:
                        bch.addBox(5.0, 11.0, 5.0, 11.0, 16.0, 11.0);
                        break;
                    case WEST:
                        bch.addBox(0.0, 5.0, 5.0, 5.0, 11.0, 11.0);
                        break;
                    default:
                        break;
                }
            }
        }
    }

    @Override
    public void writeToStream(ByteBuf data) throws IOException {
        int sides = 0;
        final IGridNode node = this.getGridNode();
        if (node != null) {
            for (IGridConnection connection : node.getConnections()) {
                final ForgeDirection direction = connection.getDirection(node);
                if (direction != ForgeDirection.UNKNOWN) {
                    sides |= 1 << direction.ordinal();
                }
            }
            this.usedChannels = ((GridNode) node).usedChannels();
        }

        try {
            if (this.getProxy()
                .getEnergy()
                .isNetworkPowered()) {
                sides |= 1 << ForgeDirection.UNKNOWN.ordinal();
            }
        } catch (GridAccessException ignored) {
            // The cable is not connected to a powered grid.
        }

        data.writeByte((byte) sides);
        data.writeInt(this.usedChannels);
    }

    @Override
    public boolean readFromStream(ByteBuf data) throws IOException {
        final int sides = data.readByte();
        final int used = data.readInt();

        final EnumSet<ForgeDirection> oldConnections = this.connections.clone();
        final boolean oldPowered = this.powered;
        final int oldUsed = this.usedChannels;

        this.connections = EnumSet.noneOf(ForgeDirection.class);
        for (ForgeDirection direction : ForgeDirection.VALID_DIRECTIONS) {
            if ((sides & (1 << direction.ordinal())) != 0) {
                this.connections.add(direction);
            }
        }
        this.powered = (sides & (1 << ForgeDirection.UNKNOWN.ordinal())) != 0;
        this.usedChannels = Math.max(0, used);

        return !oldConnections.equals(this.connections) || oldPowered != this.powered || oldUsed != this.usedChannels;
    }

    /** Number of lit stripes (0..8) for the currently synced channel usage. */
    public int getLitStripes() {
        if (!this.powered || this.usedChannels <= 0) return 0;
        int lit = (int) (((long) this.usedChannels * STRIPE_COUNT + this.capacity - 1L) / this.capacity);
        if (lit > STRIPE_COUNT) lit = STRIPE_COUNT;
        return Math.max(1, lit);
    }

    public int getUsedChannels() {
        return this.usedChannels;
    }

    public EnumSet<ForgeDirection> getConnections() {
        return this.connections;
    }

    protected boolean nonLinear(EnumSet<ForgeDirection> sides) {
        return (sides.contains(ForgeDirection.EAST) && sides.contains(ForgeDirection.WEST))
            || (sides.contains(ForgeDirection.NORTH) && sides.contains(ForgeDirection.SOUTH))
            || (sides.contains(ForgeDirection.UP) && sides.contains(ForgeDirection.DOWN));
    }

    protected boolean isDenseNeighbor(ForgeDirection of) {
        final TileEntity tile = this.getTile();
        if (tile == null || tile.getWorldObj() == null) return false;
        final TileEntity other = tile.getWorldObj()
            .getTileEntity(tile.xCoord + of.offsetX, tile.yCoord + of.offsetY, tile.zCoord + of.offsetZ);
        if (other instanceof IGridHost) {
            return ((IGridHost) other).getCableConnectionType(of.getOpposite()) == AECableType.DENSE;
        }
        return false;
    }

    protected boolean isSmartNeighbor(ForgeDirection of) {
        final TileEntity tile = this.getTile();
        if (tile == null || tile.getWorldObj() == null) return false;
        final TileEntity other = tile.getWorldObj()
            .getTileEntity(tile.xCoord + of.offsetX, tile.yCoord + of.offsetY, tile.zCoord + of.offsetZ);
        if (other instanceof IGridHost) {
            return ((IGridHost) other).getCableConnectionType(of.getOpposite()) == AECableType.SMART;
        }
        return false;
    }

    @SideOnly(Side.CLIENT)
    protected IIcon smartIcon() {
        return CableTextures.smart(this.tier);
    }

    @SideOnly(Side.CLIENT)
    protected IIcon denseIcon() {
        return CableTextures.dense(this.tier);
    }

    @SideOnly(Side.CLIENT)
    protected IIcon channelIcon(int stripes, boolean secondLayer) {
        return CableTextures.channel(stripes, secondLayer);
    }

    @SideOnly(Side.CLIENT)
    protected void setSmartConnectionRotations(ForgeDirection of, RenderBlocks renderer) {
        switch (of) {
            case UP:
            case DOWN:
                renderer.uvRotateTop = 0;
                renderer.uvRotateBottom = 0;
                renderer.uvRotateSouth = 3;
                renderer.uvRotateEast = 3;
                break;
            case NORTH:
            case SOUTH:
                renderer.uvRotateTop = 3;
                renderer.uvRotateBottom = 3;
                renderer.uvRotateNorth = 1;
                renderer.uvRotateSouth = 2;
                renderer.uvRotateWest = 1;
                break;
            case EAST:
            case WEST:
                renderer.uvRotateEast = 2;
                renderer.uvRotateWest = 1;
                renderer.uvRotateBottom = 2;
                renderer.uvRotateTop = 1;
                renderer.uvRotateSouth = 3;
                renderer.uvRotateNorth = 0;
                break;
            default:
                break;
        }
    }

    @SideOnly(Side.CLIENT)
    protected void resetRotations(RenderBlocks renderer) {
        renderer.uvRotateBottom = renderer.uvRotateEast = renderer.uvRotateNorth = renderer.uvRotateSouth = renderer.uvRotateTop = renderer.uvRotateWest = 0;
    }

    @SideOnly(Side.CLIENT)
    protected void renderAllFaces(AEBaseBlock block, int x, int y, int z, IPartRenderHelper rh, RenderBlocks renderer) {
        rh.setBounds(
            (float) renderer.renderMinX * 16.0f,
            (float) renderer.renderMinY * 16.0f,
            (float) renderer.renderMinZ * 16.0f,
            (float) renderer.renderMaxX * 16.0f,
            (float) renderer.renderMaxY * 16.0f,
            (float) renderer.renderMaxZ * 16.0f);
        rh.renderFace(
            x,
            y,
            z,
            block.getRendererInstance()
                .getTexture(ForgeDirection.WEST),
            ForgeDirection.WEST,
            renderer);
        rh.renderFace(
            x,
            y,
            z,
            block.getRendererInstance()
                .getTexture(ForgeDirection.EAST),
            ForgeDirection.EAST,
            renderer);
        rh.renderFace(
            x,
            y,
            z,
            block.getRendererInstance()
                .getTexture(ForgeDirection.NORTH),
            ForgeDirection.NORTH,
            renderer);
        rh.renderFace(
            x,
            y,
            z,
            block.getRendererInstance()
                .getTexture(ForgeDirection.SOUTH),
            ForgeDirection.SOUTH,
            renderer);
        rh.renderFace(
            x,
            y,
            z,
            block.getRendererInstance()
                .getTexture(ForgeDirection.DOWN),
            ForgeDirection.DOWN,
            renderer);
        rh.renderFace(
            x,
            y,
            z,
            block.getRendererInstance()
                .getTexture(ForgeDirection.UP),
            ForgeDirection.UP,
            renderer);
    }

    /** Draws the two channel layers over the bounds currently occupied by the renderer. */
    @SideOnly(Side.CLIENT)
    protected void renderChannelOverlay(int x, int y, int z, IPartRenderHelper rh, RenderBlocks renderer) {
        final int lit = this.getLitStripes();
        final IIcon firstIcon = new TaughtIcon(this.channelIcon(Math.min(lit, 4), false), -0.2f);
        final IIcon secondIcon = new TaughtIcon(this.channelIcon(Math.max(0, lit - 4), true), -0.2f);

        Tessellator.instance.setBrightness(15 << 20 | 15 << 4);
        Tessellator.instance.setColorOpaque_I(0xFFFFFF);

        rh.setTexture(firstIcon, firstIcon, firstIcon, firstIcon, firstIcon, firstIcon);
        this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);

        rh.setTexture(secondIcon, secondIcon, secondIcon, secondIcon, secondIcon, secondIcon);
        this.renderAllFaces((AEBaseBlock) rh.getBlock(), x, y, z, rh, renderer);
    }

    @SideOnly(Side.CLIENT)
    protected void renderChannelOverlayRotated(int x, int y, int z, IPartRenderHelper rh, RenderBlocks renderer,
        ForgeDirection of) {
        this.setSmartConnectionRotations(of, renderer);
        this.renderChannelOverlay(x, y, z, rh, renderer);
        this.resetRotations(renderer);
    }

    @SideOnly(Side.CLIENT)
    protected void renderSmartConnection(int x, int y, int z, IPartRenderHelper rh, RenderBlocks renderer,
        ForgeDirection of) {
        rh.setFacesToRender(EnumSet.complementOf(EnumSet.of(of)));
        rh.setTexture(this.smartIcon());
        switch (of) {
            case DOWN:
                rh.setBounds(5, 0, 5, 11, 5, 11);
                break;
            case EAST:
                rh.setBounds(11, 5, 5, 16, 11, 11);
                break;
            case NORTH:
                rh.setBounds(5, 5, 0, 11, 11, 5);
                break;
            case SOUTH:
                rh.setBounds(5, 5, 11, 11, 11, 16);
                break;
            case UP:
                rh.setBounds(5, 11, 5, 11, 16, 11);
                break;
            case WEST:
                rh.setBounds(0, 5, 5, 5, 11, 11);
                break;
            default:
                return;
        }
        rh.renderBlock(x, y, z, renderer);
        rh.setFacesToRender(EnumSet.allOf(ForgeDirection.class));
        this.renderChannelOverlayRotated(x, y, z, rh, renderer, of);
    }

    @SideOnly(Side.CLIENT)
    protected void renderCoveredConnection(int x, int y, int z, IPartRenderHelper rh, RenderBlocks renderer,
        ForgeDirection of) {
        rh.setFacesToRender(EnumSet.complementOf(EnumSet.of(of)));
        rh.setTexture(this.smartIcon());
        switch (of) {
            case DOWN:
                rh.setBounds(6, 0, 6, 10, 5, 10);
                break;
            case EAST:
                rh.setBounds(11, 6, 6, 16, 10, 10);
                break;
            case NORTH:
                rh.setBounds(6, 6, 0, 10, 10, 5);
                break;
            case SOUTH:
                rh.setBounds(6, 6, 11, 10, 10, 16);
                break;
            case UP:
                rh.setBounds(6, 11, 6, 10, 16, 10);
                break;
            case WEST:
                rh.setBounds(0, 6, 6, 5, 10, 10);
                break;
            default:
                return;
        }
        rh.renderBlock(x, y, z, renderer);
        rh.setFacesToRender(EnumSet.allOf(ForgeDirection.class));
        this.renderChannelOverlayRotated(x, y, z, rh, renderer, of);
    }

    @SideOnly(Side.CLIENT)
    protected void renderDenseConnection(int x, int y, int z, IPartRenderHelper rh, RenderBlocks renderer,
        ForgeDirection of) {
        rh.setFacesToRender(EnumSet.complementOf(EnumSet.of(of, of.getOpposite())));
        rh.setTexture(this.smartIcon());
        switch (of) {
            case DOWN:
                rh.setBounds(4, 0, 4, 12, 5, 12);
                break;
            case EAST:
                rh.setBounds(11, 4, 4, 16, 12, 12);
                break;
            case NORTH:
                rh.setBounds(4, 4, 0, 12, 12, 5);
                break;
            case SOUTH:
                rh.setBounds(4, 4, 11, 12, 12, 16);
                break;
            case UP:
                rh.setBounds(4, 11, 4, 12, 16, 12);
                break;
            case WEST:
                rh.setBounds(0, 4, 4, 5, 12, 12);
                break;
            default:
                return;
        }
        rh.renderBlock(x, y, z, renderer);
        rh.setFacesToRender(EnumSet.allOf(ForgeDirection.class));
        this.renderChannelOverlayRotated(x, y, z, rh, renderer, of);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getBreakingTexture() {
        return this.smartIcon();
    }

    @SideOnly(Side.CLIENT)
    protected void renderInventoryBase(IPartRenderHelper rh, RenderBlocks renderer) {
        GL11.glTranslated(0.0, 0.0, 0.3);
        rh.setBounds(5.0f, 5.0f, 2.0f, 11.0f, 11.0f, 14.0f);
    }
}
