package ru.beggar.berlit.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.wireless.TileEntityWirelessConnector;
import ru.beggar.berlit.ae2.wireless.TileEntityWirelessHub;
import ru.beggar.berlit.ae2.wireless.WirelessLinkManager;

/** Client asks for the current state of one wireless connector (name, capacity and link). */
public class PacketConnectorSyncRequest implements IMessage {

    private int x;
    private int y;
    private int z;

    public PacketConnectorSyncRequest() {}

    public PacketConnectorSyncRequest(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
    }

    public static class Handler implements IMessageHandler<PacketConnectorSyncRequest, IMessage> {

        @Override
        public IMessage onMessage(PacketConnectorSyncRequest message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) return null;
            final World world = player.worldObj;
            final TileEntity tile = world.getTileEntity(message.x, message.y, message.z);
            if (!(tile instanceof TileEntityWirelessConnector)) return null;
            final TileEntityWirelessConnector connector = (TileEntityWirelessConnector) tile;
            if (!connector.isUseableByPlayer(player)) return null;

            WirelessLinkManager.validateConnector(connector);
            String partnerName = "";
            int partnerCapacity = 0;
            if (connector.hasPartner()) {
                final int px = connector.getPartnerX();
                final int py = connector.getPartnerY();
                final int pz = connector.getPartnerZ();
                if (world.getChunkProvider()
                    .chunkExists(px >> 4, pz >> 4)) {
                    final TileEntity partner = world.getTileEntity(px, py, pz);
                    if (partner instanceof TileEntityWirelessConnector) {
                        partnerName = ((TileEntityWirelessConnector) partner).getCustomName();
                        partnerCapacity = ((TileEntityWirelessConnector) partner).getChannelCapacity();
                    } else if (partner instanceof TileEntityWirelessHub) {
                        partnerCapacity = ((TileEntityWirelessHub) partner).getChannelCapacity();
                    }
                }
            }

            ModNetwork.INSTANCE.sendTo(
                new PacketConnectorSync(
                    connector.xCoord,
                    connector.yCoord,
                    connector.zCoord,
                    connector.getCustomName(),
                    connector.getChannelCapacity(),
                    connector.getPartnerType(),
                    connector.getPartnerX(),
                    connector.getPartnerY(),
                    connector.getPartnerZ(),
                    partnerName,
                    partnerCapacity),
                player);
            return null;
        }
    }
}
