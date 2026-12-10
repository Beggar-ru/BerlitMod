package ru.beggar.berlit.network;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import ru.beggar.berlit.armor.ArmorSettings;
import ru.beggar.berlit.armor.ItemInfinityArmor;
import ru.beggar.berlit.client.ArmorClientState;

/** Server confirms an armour setting so the client stays in sync even if the GUI is open alone. */
public class PacketArmorSettingSync implements IMessage {

    private int slot;
    private String key;
    private int value;

    public PacketArmorSettingSync() {}

    public PacketArmorSettingSync(int slot, String key, int value) {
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

    public static class Handler implements IMessageHandler<PacketArmorSettingSync, IMessage> {

        @Override
        public IMessage onMessage(final PacketArmorSettingSync message, MessageContext ctx) {
            Minecraft.getMinecraft()
                .func_152344_a(new Runnable() {

                    @Override
                    public void run() {
                        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
                        if (player == null) return;
                        if (message.slot < 0 || message.slot >= player.inventory.armorInventory.length) return;

                        ItemStack stack = player.inventory.armorInventory[message.slot];
                        if (stack == null || !(stack.getItem() instanceof ItemInfinityArmor)) return;
                        ArmorSettings.setValue(stack, message.key, message.value);
                        ArmorClientState.refresh(player);
                    }
                });
            return null;
        }
    }
}
