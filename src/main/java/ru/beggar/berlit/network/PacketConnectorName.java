package ru.beggar.berlit.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.wireless.TileEntityWirelessConnector;
import ru.beggar.berlit.ae2.wireless.WirelessLinkManager;

/** Client sends the connector's new custom name. */
public class PacketConnectorName implements IMessage {

    private int x;
    private int y;
    private int z;
    private String name;

    public PacketConnectorName() {}

    public PacketConnectorName(int x, int y, int z, String name) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.name = name;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.name = ByteBufUtils.readUTF8String(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        ByteBufUtils.writeUTF8String(buf, this.name == null ? "" : this.name);
    }

    public static class Handler implements IMessageHandler<PacketConnectorName, IMessage> {

        @Override
        public IMessage onMessage(PacketConnectorName message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) return null;
            final World world = player.worldObj;
            final TileEntity tile = world.getTileEntity(message.x, message.y, message.z);
            if (!(tile instanceof TileEntityWirelessConnector)) return null;
            final TileEntityWirelessConnector connector = (TileEntityWirelessConnector) tile;
            if (!connector.isUseableByPlayer(player)) return null;

            connector.setCustomName(message.name);
            WirelessLinkManager.onConnectorRenamed(connector);
            return null;
        }
    }
}
