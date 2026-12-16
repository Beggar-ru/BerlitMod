package ru.beggar.berlit.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.wireless.GuiWirelessConnector;

/** Server answer with the connector's editable name and link state. */
public class PacketConnectorSync implements IMessage {

    public int x;
    public int y;
    public int z;
    public String name;
    public int capacity;
    public int partnerType;
    public int partnerX;
    public int partnerY;
    public int partnerZ;
    public String partnerName;
    public int partnerCapacity;

    public PacketConnectorSync() {}

    public PacketConnectorSync(int x, int y, int z, String name, int capacity, int partnerType, int partnerX,
        int partnerY, int partnerZ, String partnerName, int partnerCapacity) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.name = name;
        this.capacity = capacity;
        this.partnerType = partnerType;
        this.partnerX = partnerX;
        this.partnerY = partnerY;
        this.partnerZ = partnerZ;
        this.partnerName = partnerName;
        this.partnerCapacity = partnerCapacity;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.name = ByteBufUtils.readUTF8String(buf);
        this.capacity = buf.readInt();
        this.partnerType = buf.readInt();
        this.partnerX = buf.readInt();
        this.partnerY = buf.readInt();
        this.partnerZ = buf.readInt();
        this.partnerName = ByteBufUtils.readUTF8String(buf);
        this.partnerCapacity = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        ByteBufUtils.writeUTF8String(buf, this.name == null ? "" : this.name);
        buf.writeInt(this.capacity);
        buf.writeInt(this.partnerType);
        buf.writeInt(this.partnerX);
        buf.writeInt(this.partnerY);
        buf.writeInt(this.partnerZ);
        ByteBufUtils.writeUTF8String(buf, this.partnerName == null ? "" : this.partnerName);
        buf.writeInt(this.partnerCapacity);
    }

    public static class Handler implements IMessageHandler<PacketConnectorSync, IMessage> {

        @Override
        public IMessage onMessage(final PacketConnectorSync message, MessageContext ctx) {
            Minecraft.getMinecraft()
                .func_152344_a(new Runnable() {

                    @Override
                    public void run() {
                        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
                        if (!(screen instanceof GuiWirelessConnector)) return;
                        final GuiWirelessConnector gui = (GuiWirelessConnector) screen;
                        if (!gui.matches(message.x, message.y, message.z)) return;
                        gui.applySync(
                            message.name,
                            message.capacity,
                            message.partnerType,
                            message.partnerX,
                            message.partnerY,
                            message.partnerZ,
                            message.partnerName,
                            message.partnerCapacity);
                    }
                });
            return null;
        }
    }
}
