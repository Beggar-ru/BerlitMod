package ru.beggar.berlit.ae2.wireless;

import java.util.EnumSet;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import appeng.api.AEApi;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridBlock;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionHost;
import appeng.api.util.AECableType;
import appeng.api.util.AEColor;
import appeng.api.util.DimensionalCoord;
import ru.beggar.berlit.ae2.channel.IBerlitChannelLimit;

/**
 * Shared AE2 grid node for the wireless connectors and the wireless hub. The node behaves like a cable
 * (PREFERRED, no REQUIRE_CHANNEL) but its channel budget comes from {@link IBerlitChannelLimit}.
 */
public abstract class TileEntityWirelessEndpoint extends TileEntity
    implements IGridHost, IActionHost, IBerlitChannelLimit {

    protected IGridNode node;
    private int linkTickCounter = 0;

    protected IGridNode getNode() {
        if (worldObj != null && worldObj.isRemote) return null;
        if (node == null) {
            node = AEApi.instance()
                .createGridNode(new GridBlock());
        }
        return node;
    }

    /** Server-side grid node, used by the wireless link manager. */
    public IGridNode getLinkNode() {
        return getNode();
    }

    @Override
    public IGridNode getGridNode(ForgeDirection dir) {
        return getNode();
    }

    @Override
    public IGridNode getActionableNode() {
        return getNode();
    }

    @Override
    public AECableType getCableConnectionType(ForgeDirection dir) {
        return AECableType.SMART;
    }

    @Override
    public void securityBreak() {}

    @Override
    public void validate() {
        super.validate();
        if (worldObj != null && !worldObj.isRemote) {
            getNode().updateState();
        }
    }

    @Override
    public void invalidate() {
        if (node != null) {
            node.destroy();
            node = null;
        }
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        if (node != null) {
            node.destroy();
            node = null;
        }
        super.onChunkUnload();
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote) return;
        if (--this.linkTickCounter <= 0) {
            this.linkTickCounter = 20;
            this.onLinkTick();
        }
    }

    /** Called once a second on the server; endpoints use it to heal/recreate wireless links. */
    protected void onLinkTick() {}

    protected abstract ItemStack getMachineStack();

    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj != null && worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    private final class GridBlock implements IGridBlock {

        @Override
        public double getIdlePowerUsage() {
            return 0.0D;
        }

        @Override
        public EnumSet<GridFlags> getFlags() {
            return EnumSet.of(GridFlags.PREFERRED);
        }

        @Override
        public boolean isWorldAccessible() {
            return true;
        }

        @Override
        public DimensionalCoord getLocation() {
            return new DimensionalCoord(TileEntityWirelessEndpoint.this);
        }

        @Override
        public AEColor getGridColor() {
            return AEColor.Transparent;
        }

        @Override
        public void onGridNotification(appeng.api.networking.GridNotification notification) {}

        @Override
        public void setNetworkStatus(appeng.api.networking.IGrid grid, int channelsInUse) {}

        @Override
        public EnumSet<ForgeDirection> getConnectableSides() {
            return EnumSet.allOf(ForgeDirection.class);
        }

        @Override
        public IGridHost getMachine() {
            return TileEntityWirelessEndpoint.this;
        }

        @Override
        public void gridChanged() {}

        @Override
        public ItemStack getMachineRepresentation() {
            return getMachineStack();
        }
    }
}
