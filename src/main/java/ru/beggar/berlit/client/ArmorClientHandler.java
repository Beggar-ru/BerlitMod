package ru.beggar.berlit.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ru.beggar.berlit.armor.ArmorSet;
import ru.beggar.berlit.armor.ArmorSettings;
import ru.beggar.berlit.gui.GuiArmorSettings;

@SideOnly(Side.CLIENT)
public class ArmorClientHandler {

    public static final KeyBinding KEY = new KeyBinding("key.berlit.armor", Keyboard.KEY_B, "key.categories.berlit");

    private static boolean lastXray;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        ArmorClientState.refresh(mc.thePlayer);
        boolean xray = ArmorClientState.isXrayActive();
        if (xray != lastXray) {
            lastXray = xray;
            if (mc.renderGlobal != null) mc.renderGlobal.loadRenderers();
        }

        if (KEY.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new GuiArmorSettings());
        }
    }

    /** Direct flight motion: configurable horizontal/vertical speed and almost no drift. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player == null || !event.player.worldObj.isRemote) return;
        if (!(event.player instanceof EntityPlayerSP)) return;
        EntityPlayerSP player = (EntityPlayerSP) event.player;
        ItemStack chest = ArmorSet.chest(player);
        if (!ArmorSet.hasChest(player) || !player.capabilities.isFlying || player.movementInput == null) return;

        int horizontal = ArmorSettings.getLevel(chest, ArmorSettings.FLIGHT_SPEED);
        int vertical = ArmorSettings.getLevel(chest, ArmorSettings.VERTICAL_SPEED);
        double speed = 0.05D * (1 + horizontal);

        double forward = player.movementInput.moveForward;
        double strafe = player.movementInput.moveStrafe;
        if (forward != 0.0D || strafe != 0.0D) {
            double length = Math.sqrt(forward * forward + strafe * strafe);
            forward /= length;
            strafe /= length;
            float yaw = player.rotationYaw * (float) Math.PI / 180.0F;
            player.motionX = (strafe * Math.cos(yaw) - forward * Math.sin(yaw)) * speed;
            player.motionZ = (strafe * Math.sin(yaw) + forward * Math.cos(yaw)) * speed;
        } else {
            // Damped inertia: release the keys and the suit stops almost immediately.
            player.motionX *= 0.5D;
            player.motionZ *= 0.5D;
        }

        double verticalSpeed = 0.05D * (1 + vertical);
        if (player.movementInput.jump) {
            player.motionY = verticalSpeed;
        } else if (player.movementInput.sneak) {
            player.motionY = -verticalSpeed;
        } else {
            player.motionY *= 0.5D;
        }
    }
}
