package ru.beggar.berlit.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.ae2.level.TileEntityLevelMaintainer;

/** Client updates one level maintainer slot (item copy, target amount and enabled flag). */
public class PacketLevelMaintainerSet implements IMessage {

    private int x;
    private int y;
    private int z;
    private int slot;
    private ItemStack stack;
    private int target;
    private boolean enabled;

    public PacketLevelMaintainerSet() {}

    public PacketLevelMaintainerSet(int x, int y, int z, int slot, ItemStack stack, int target, boolean enabled) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.slot = slot;
        this.stack = stack;
        this.target = target;
        this.enabled = enabled;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.x = buf.readInt();
        this.y = buf.readInt();
        this.z = buf.readInt();
        this.slot = buf.readInt();
        this.stack = ByteBufUtils.readItemStack(buf);
        this.target = buf.readInt();
        this.enabled = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        buf.writeInt(this.slot);
        ByteBufUtils.writeItemStack(buf, this.stack);
        buf.writeInt(this.target);
        buf.writeBoolean(this.enabled);
    }

    public static class Handler implements IMessageHandler<PacketLevelMaintainerSet, IMessage> {

        @Override
        public IMessage onMessage(PacketLevelMaintainerSet message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null) return null;
            final World world = player.worldObj;
            final TileEntity tile = world.getTileEntity(message.x, message.y, message.z);
            if (!(tile instanceof TileEntityLevelMaintainer)) return null;
            final TileEntityLevelMaintainer maintainer = (TileEntityLevelMaintainer) tile;
            if (!maintainer.isUseableByPlayer(player)) return null;
            maintainer.setSlot(message.slot, message.stack, message.target, message.enabled);
            return null;
        }
    }
}
