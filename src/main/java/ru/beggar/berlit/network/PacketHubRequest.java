package ru.beggar.berlit.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.wireless.TileEntityWirelessHub;
import ru.beggar.berlit.ae2.wireless.WirelessLinkManager;

/** Client asks for one page of the hub's connected connectors. */
public class PacketHubRequest implements IMessage {

    private int x;
    private int y;
    private int z;
    private int page;

    public PacketHubRequest() {}

    public PacketHubRequest(int x, int y, int z, int page) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.page = page;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.page = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        buf.writeInt(this.page);
    }

    public static class Handler implements IMessageHandler<PacketHubRequest, IMessage> {

        @Override
        public IMessage onMessage(PacketHubRequest message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) return null;
            final World world = player.worldObj;
            final TileEntity tile = world.getTileEntity(message.x, message.y, message.z);
            if (!(tile instanceof TileEntityWirelessHub)) return null;
            final TileEntityWirelessHub hub = (TileEntityWirelessHub) tile;
            if (!hub.isUseableByPlayer(player)) return null;

            WirelessLinkManager.validateHub(hub);

            final List<TileEntityWirelessHub.LinkEntry> all = hub.getLinks();
            final int pageSize = TileEntityWirelessHub.GUI_PAGE_SIZE;
            final int total = all.size();
            final int maxPage = Math.max(0, (total - 1) / pageSize);
            final int page = Math.max(0, Math.min(maxPage, message.page));
            final int start = page * pageSize;
            final int end = Math.min(total, start + pageSize);

            final List<TileEntityWirelessHub.LinkEntry> pageEntries = new ArrayList<TileEntityWirelessHub.LinkEntry>();
            for (int i = start; i < end; i++) {
                final TileEntityWirelessHub.LinkEntry entry = all.get(i);
                String name = entry.name == null ? "" : entry.name;
                if (world.getChunkProvider()
                    .chunkExists(entry.x >> 4, entry.z >> 4)) {
                    final TileEntity connectorTile = world.getTileEntity(entry.x, entry.y, entry.z);
                    if (connectorTile instanceof ru.beggar.berlit.ae2.wireless.TileEntityWirelessConnector) {
                        name = ((ru.beggar.berlit.ae2.wireless.TileEntityWirelessConnector) connectorTile)
                            .getCustomName();
                    }
                }
                final TileEntityWirelessHub.LinkEntry copy = new TileEntityWirelessHub.LinkEntry(
                    entry.dim,
                    entry.x,
                    entry.y,
                    entry.z,
                    name);
                pageEntries.add(copy);
            }

            ModNetwork.INSTANCE
                .sendTo(new PacketHubSync(hub.xCoord, hub.yCoord, hub.zCoord, page, total, pageEntries), player);
            return null;
        }
    }
}
