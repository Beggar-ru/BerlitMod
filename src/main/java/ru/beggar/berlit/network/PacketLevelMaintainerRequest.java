package ru.beggar.berlit.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.level.TileEntityLevelMaintainer;

/** Client asks for the level maintainer's current ten-slot configuration. */
public class PacketLevelMaintainerRequest implements IMessage {

    private int x;
    private int y;
    private int z;

    public PacketLevelMaintainerRequest() {}

    public PacketLevelMaintainerRequest(int x, int y, int z) {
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

    public static class Handler implements IMessageHandler<PacketLevelMaintainerRequest, IMessage> {

        @Override
        public IMessage onMessage(PacketLevelMaintainerRequest message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) return null;
            final World world = player.worldObj;
            final TileEntity tile = world.getTileEntity(message.x, message.y, message.z);
            if (!(tile instanceof TileEntityLevelMaintainer)) return null;
            final TileEntityLevelMaintainer maintainer = (TileEntityLevelMaintainer) tile;
            if (!maintainer.isUseableByPlayer(player)) return null;

            final ItemStack[] items = new ItemStack[TileEntityLevelMaintainer.SLOTS];
            final int[] targets = new int[TileEntityLevelMaintainer.SLOTS];
            final boolean[] enabled = new boolean[TileEntityLevelMaintainer.SLOTS];
            for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
                items[i] = maintainer.getSlotItem(i);
                targets[i] = maintainer.getTarget(i);
                enabled[i] = maintainer.isSlotEnabled(i);
            }

            ModNetwork.INSTANCE.sendTo(
                new PacketLevelMaintainerSync(
                    maintainer.xCoord,
                    maintainer.yCoord,
                    maintainer.zCoord,
                    items,
                    targets,
                    enabled),
                player);
            return null;
        }
    }
}
