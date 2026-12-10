package ru.beggar.berlit.network;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.armor.ArmorSettings;
import ru.beggar.berlit.armor.ItemInfinityArmor;

/** Client changes one toggle or level on an equipped Berlit armour piece. */
public class PacketArmorSetting implements IMessage {

    private int slot;
    private String key;
    private int value;

    public PacketArmorSetting() {}

    public PacketArmorSetting(int slot, String key, int value) {
        this.slot = slot;
        this.key = key;
        this.value = value;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        slot = buf.readByte();
        key = ByteBufUtils.readUTF8String(buf);
        value = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(slot);
        ByteBufUtils.writeUTF8String(buf, key);
        buf.writeInt(value);
    }

    public static class Handler implements IMessageHandler<PacketArmorSetting, IMessage> {

        @Override
        public IMessage onMessage(PacketArmorSetting message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            if (player == null || !ArmorSettings.isKnownKey(message.key)) return null;
            if (message.slot < 0 || message.slot >= player.inventory.armorInventory.length) return null;

            ItemStack stack = player.inventory.armorInventory[message.slot];
            if (stack == null || !(stack.getItem() instanceof ItemInfinityArmor)) return null;

            ArmorSettings.setValue(stack, message.key, message.value);
            player.inventory.markDirty();
            player.inventoryContainer.detectAndSendChanges();
            ModNetwork.INSTANCE.sendTo(new PacketArmorSettingSync(message.slot, message.key, message.value), player);
            return null;
        }
    }
}
