package ru.beggar.berlit.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.level.GuiLevelMaintainer;
import ru.beggar.berlit.ae2.level.TileEntityLevelMaintainer;

/** Server answer with the level maintainer's ten configured slots. */
public class PacketLevelMaintainerSync implements IMessage {

    private int x;
    private int y;
    private int z;
    private final ItemStack[] items = new ItemStack[TileEntityLevelMaintainer.SLOTS];
    private final int[] targets = new int[TileEntityLevelMaintainer.SLOTS];
    private final boolean[] enabled = new boolean[TileEntityLevelMaintainer.SLOTS];

    public PacketLevelMaintainerSync() {}

    public PacketLevelMaintainerSync(int x, int y, int z, ItemStack[] items, int[] targets, boolean[] enabled) {
        this.x = x;
        this.y = y;
        this.z = z;
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            this.items[i] = i < items.length ? items[i] : null;
            this.targets[i] = i < targets.length ? targets[i] : 0;
            this.enabled[i] = i < enabled.length && enabled[i];
        }
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            this.items[i] = ByteBufUtils.readItemStack(buf);
            this.targets[i] = buf.readInt();
            this.enabled[i] = buf.readBoolean();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            ByteBufUtils.writeItemStack(buf, this.items[i]);
            buf.writeInt(this.targets[i]);
            buf.writeBoolean(this.enabled[i]);
        }
    }

    public static class Handler implements IMessageHandler<PacketLevelMaintainerSync, IMessage> {

        @Override
        public IMessage onMessage(final PacketLevelMaintainerSync message, MessageContext ctx) {
            Minecraft.getMinecraft()
                .func_152344_a(new Runnable() {

                    @Override
                    public void run() {
                        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
                        if (!(screen instanceof GuiLevelMaintainer)) return;
                        final GuiLevelMaintainer gui = (GuiLevelMaintainer) screen;
                        if (!gui.matches(message.x, message.y, message.z)) return;
                        gui.applySync(message.items, message.targets, message.enabled);
                    }
                });
            return null;
        }
    }
}
