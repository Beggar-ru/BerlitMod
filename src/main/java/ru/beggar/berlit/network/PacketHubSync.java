package ru.beggar.berlit.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.wireless.GuiWirelessHub;
import ru.beggar.berlit.ae2.wireless.TileEntityWirelessHub;

/** Server answer with one page of hub entries. */
public class PacketHubSync implements IMessage {

    public int x;
    public int y;
    public int z;
    public int page;
    public int total;
    public List<TileEntityWirelessHub.LinkEntry> entries = new ArrayList<TileEntityWirelessHub.LinkEntry>();

    public PacketHubSync() {}

    public PacketHubSync(int x, int y, int z, int page, int total, List<TileEntityWirelessHub.LinkEntry> entries) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.page = page;
        this.total = total;
        this.entries = entries;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.page = buf.readInt();
        this.total = buf.readInt();
        final int count = buf.readInt();
        this.entries = new ArrayList<TileEntityWirelessHub.LinkEntry>();
        for (int i = 0; i < count; i++) {
            final int dim = buf.readInt();
            final int ex = buf.readInt();
            final int ey = buf.readInt();
            final int ez = buf.readInt();
            final String name = ByteBufUtils.readUTF8String(buf);
            this.entries.add(new TileEntityWirelessHub.LinkEntry(dim, ex, ey, ez, name));
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        buf.writeInt(this.page);
        buf.writeInt(this.total);
        buf.writeInt(this.entries == null ? 0 : this.entries.size());
        if (this.entries == null) return;
        for (TileEntityWirelessHub.LinkEntry entry : this.entries) {
            buf.writeInt(entry.dim);
            buf.writeInt(entry.x);
            buf.writeInt(entry.y);
            buf.writeInt(entry.z);
            ByteBufUtils.writeUTF8String(buf, entry.name == null ? "" : entry.name);
        }
    }

    public static class Handler implements IMessageHandler<PacketHubSync, IMessage> {

        @Override
        public IMessage onMessage(final PacketHubSync message, MessageContext ctx) {
            Minecraft.getMinecraft()
                .func_152344_a(new Runnable() {

                    @Override
                    public void run() {
                        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
                        if (!(screen instanceof GuiWirelessHub)) return;
                        final GuiWirelessHub gui = (GuiWirelessHub) screen;
                        if (!gui.matches(message.x, message.y, message.z)) return;
                        gui.applySync(message.page, message.total, message.entries);
                    }
                });
            return null;
        }
    }
}
