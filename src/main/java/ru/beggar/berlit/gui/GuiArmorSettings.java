package ru.beggar.berlit.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;

import ru.beggar.berlit.armor.ArmorSet;
import ru.beggar.berlit.armor.ArmorSettings;
import ru.beggar.berlit.armor.ItemInfinityArmor;
import ru.beggar.berlit.client.ArmorClientState;
import ru.beggar.berlit.network.ModNetwork;
import ru.beggar.berlit.network.PacketArmorSetting;

/** Berlit-styled armour configuration screen, opened with B. */
public class GuiArmorSettings extends GuiScreen {

    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 226;
    private static final int ROW_HEIGHT = 26;

    private static final String[] TABS = { "helmet", "chest", "legs", "boots", "set" };
    private static final String[] TAB_KEYS = { "berlit.armor.tab.helmet", "berlit.armor.tab.chest",
        "berlit.armor.tab.legs", "berlit.armor.tab.boots", "berlit.armor.tab.set" };

    private final List<Option> options = new ArrayList<Option>();

    private int panelX;
    private int panelY;
    private int tab;

    @Override
    public void initGui() {
        panelX = (width - PANEL_WIDTH) / 2;
        panelY = (height - PANEL_HEIGHT) / 2;
        buttonList.clear();
        for (int i = 0; i < TABS.length; i++) {
            buttonList.add(
                new ThemedButton(
                    i,
                    panelX + 8 + i * 69,
                    panelY + 25,
                    65,
                    18,
                    StatCollector.translateToLocal(TAB_KEYS[i])));
        }
        rebuildOptions();
    }

    private void rebuildOptions() {
        options.clear();
        EntityPlayer player = mc.thePlayer;
        if (player == null) return;

        if (tab == 0) {
            addOptions(
                ArmorSet.HELMET,
                true,
                ArmorSettings.NIGHT_VISION,
                ArmorSettings.FOOD_REGEN,
                ArmorSettings.HAZMAT,
                ArmorSettings.RADIATION_GUARD);
        } else if (tab == 1) {
            addOptions(ArmorSet.CHEST, true, ArmorSettings.FLIGHT);
            addOptions(ArmorSet.CHEST, false, ArmorSettings.FLIGHT_SPEED, ArmorSettings.VERTICAL_SPEED);
        } else if (tab == 2) {
            addOptions(ArmorSet.LEGS, false, ArmorSettings.RUN_SPEED);
            addOptions(ArmorSet.LEGS, true, ArmorSettings.FIRE_GUARD);
        } else if (tab == 3) {
            addOptions(ArmorSet.BOOTS, false, ArmorSettings.JUMP_BOOST);
            addOptions(ArmorSet.BOOTS, true, ArmorSettings.FALL_GUARD);
        } else {
            addOptions(ArmorSet.CHEST, true, ArmorSettings.XRAY, ArmorSettings.PHASE);
        }
    }

    private void addOptions(int armorSlot, boolean toggle, String... keys) {
        for (String key : keys) {
            Option option = new Option();
            option.armorSlot = armorSlot;
            option.key = key;
            option.toggle = toggle;
            options.add(option);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawPanel();
        drawCenteredString(
            fontRendererObj,
            StatCollector.translateToLocal("berlit.armor.gui.title"),
            panelX + PANEL_WIDTH / 2,
            panelY + 9,
            GuiTheme.TITLE);

        super.drawScreen(mouseX, mouseY, partialTicks);
        drawRect(panelX + 8 + tab * 69, panelY + 43, panelX + 8 + tab * 69 + 65, panelY + 45, GuiTheme.ACCENT);

        int rowY = panelY + 58;
        for (Option option : options) {
            drawOption(option, rowY, mouseX, mouseY);
            rowY += ROW_HEIGHT;
        }

        if (options.isEmpty()) {
            drawCenteredString(
                fontRendererObj,
                StatCollector.translateToLocal("berlit.armor.gui.not_equipped"),
                panelX + PANEL_WIDTH / 2,
                panelY + 96,
                GuiTheme.TEXT_DISABLED);
        }

        if (tab == 4) {
            drawCenteredString(
                fontRendererObj,
                StatCollector.translateToLocal("berlit.armor.gui.full_set"),
                panelX + PANEL_WIDTH / 2,
                panelY + PANEL_HEIGHT - 20,
                GuiTheme.ACCENT);
        }

        drawHoverTip(mouseX, mouseY);
    }

    private void drawPanel() {
        drawGradientRect(
            panelX,
            panelY,
            panelX + PANEL_WIDTH,
            panelY + PANEL_HEIGHT,
            GuiTheme.PANEL_TOP,
            GuiTheme.PANEL_BOTTOM);
        mc.getTextureManager()
            .bindTexture(GuiKit.PANEL.getTexture());
        GuiKit.PANEL.draw(zLevel, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT);
        drawBracket(panelX + 4, panelY + 4, 1, 1);
        drawBracket(panelX + PANEL_WIDTH - 5, panelY + 4, -1, 1);
        drawBracket(panelX + 4, panelY + PANEL_HEIGHT - 5, 1, -1);
        drawBracket(panelX + PANEL_WIDTH - 5, panelY + PANEL_HEIGHT - 5, -1, -1);
        drawRect(panelX + 9, panelY + 21, panelX + PANEL_WIDTH - 9, panelY + 22, GuiTheme.FRAME_BORDER);
        drawRect(panelX + 9, panelY + 22, panelX + PANEL_WIDTH - 9, panelY + 23, GuiTheme.FRAME_RULE);
    }

    private void drawBracket(int x, int y, int dx, int dy) {
        int arm = 14;
        drawRect(Math.min(x, x + dx * arm), y, Math.max(x, x + dx * arm) + 1, y + 1, GuiTheme.FRAME_LIGHT);
        drawRect(x, Math.min(y, y + dy * arm), x + 1, Math.max(y, y + dy * arm) + 1, GuiTheme.FRAME_LIGHT);
    }

    private void drawOption(Option option, int rowY, int mouseX, int mouseY) {
        ItemStack stack = stack(option.armorSlot);
        boolean available = stack != null && stack.getItem() instanceof ItemInfinityArmor;
        int color = available ? GuiTheme.TEXT : GuiTheme.TEXT_DISABLED;
        fontRendererObj.drawStringWithShadow(optionLabel(option), panelX + 18, rowY + 7, color);

        if (!available) {
            drawCenteredString(
                fontRendererObj,
                StatCollector.translateToLocal("berlit.armor.gui.not_equipped.short"),
                panelX + PANEL_WIDTH - 70,
                rowY + 7,
                GuiTheme.TEXT_DISABLED);
            return;
        }

        if (option.toggle) {
            int x = panelX + PANEL_WIDTH - 104;
            int y = rowY + 4;
            boolean on = ArmorSettings.getValue(stack, option.key) != 0;
            boolean hovered = inside(mouseX, mouseY, x, y, 84, 18);
            drawRect(x, y, x + 84, y + 18, on ? 0xFF2C8C8A : GuiTheme.BUTTON_FILL);
            drawRect(x, y, x + 84, y + 1, hovered ? GuiTheme.FRAME_LIGHT : GuiTheme.BUTTON_BORDER);
            drawRect(x, y + 17, x + 84, y + 18, GuiTheme.BUTTON_BORDER);
            drawRect(x, y, x + 1, y + 18, GuiTheme.BUTTON_BORDER);
            drawRect(x + 83, y, x + 84, y + 18, GuiTheme.BUTTON_BORDER);
            drawCenteredString(
                fontRendererObj,
                StatCollector.translateToLocal(on ? "berlit.armor.value.on" : "berlit.armor.value.off"),
                x + 42,
                y + 5,
                on ? GuiTheme.TITLE : GuiTheme.TEXT);
        } else {
            int value = ArmorSettings.getValue(stack, option.key);
            int minusX = panelX + PANEL_WIDTH - 112;
            int valueX = minusX + 20;
            int plusX = valueX + 44;
            int y = rowY + 4;
            drawLevelBox(minusX, y, 18, "-", value > 0, mouseX, mouseY);
            drawRect(valueX, y, valueX + 42, y + 18, GuiTheme.BAR_TROUGH);
            drawRect(valueX, y, valueX + 42, y + 1, GuiTheme.BAR_EDGE);
            drawRect(valueX, y + 17, valueX + 42, y + 18, GuiTheme.BAR_EDGE);
            drawCenteredString(
                fontRendererObj,
                StatCollector.translateToLocalFormatted("berlit.armor.value.level", value),
                valueX + 21,
                y + 5,
                GuiTheme.ACCENT);
            drawLevelBox(plusX, y, 18, "+", value < ArmorSettings.MAX_LEVEL, mouseX, mouseY);
        }
    }

    private void drawLevelBox(int x, int y, int width, String label, boolean enabled, int mouseX, int mouseY) {
        boolean hovered = enabled && inside(mouseX, mouseY, x, y, width, 18);
        drawRect(x, y, x + width, y + 18, enabled ? GuiTheme.BUTTON_FILL : 0xFF23272F);
        drawRect(x, y, x + width, y + 1, hovered ? GuiTheme.FRAME_LIGHT : GuiTheme.BUTTON_BORDER);
        drawRect(x, y + 17, x + width, y + 18, GuiTheme.BUTTON_BORDER);
        drawRect(x, y, x + 1, y + 18, GuiTheme.BUTTON_BORDER);
        drawRect(x + width - 1, y, x + width, y + 18, GuiTheme.BUTTON_BORDER);
        drawCenteredString(
            fontRendererObj,
            label,
            x + width / 2,
            y + 5,
            enabled ? GuiTheme.TEXT : GuiTheme.TEXT_DISABLED);
    }

    private void drawHoverTip(int mouseX, int mouseY) {
        int rowY = panelY + 58;
        for (Option option : options) {
            if (inside(mouseX, mouseY, panelX + 12, rowY, PANEL_WIDTH - 24, ROW_HEIGHT)) {
                String key = "berlit.armor.option." + option.key.toLowerCase(java.util.Locale.ROOT) + ".tip";
                String tip = StatCollector.translateToLocal(key);
                if (!tip.equals(key)) {
                    drawHoveringText(java.util.Collections.singletonList(tip), mouseX, mouseY, fontRendererObj);
                }
                return;
            }
            rowY += ROW_HEIGHT;
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id >= 0 && button.id < TABS.length) {
            tab = button.id;
            rebuildOptions();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) return;

        int rowY = panelY + 58;
        for (Option option : options) {
            ItemStack stack = stack(option.armorSlot);
            if (stack != null && stack.getItem() instanceof ItemInfinityArmor) {
                if (option.toggle) {
                    int x = panelX + PANEL_WIDTH - 104;
                    if (inside(mouseX, mouseY, x, rowY + 4, 84, 18)) {
                        int current = ArmorSettings.getValue(stack, option.key);
                        apply(option, current == 0 ? 1 : 0);
                        return;
                    }
                } else {
                    int value = ArmorSettings.getValue(stack, option.key);
                    int minusX = panelX + PANEL_WIDTH - 112;
                    int valueX = minusX + 20;
                    int plusX = valueX + 44;
                    if (inside(mouseX, mouseY, minusX, rowY + 4, 18, 18)) {
                        apply(option, Math.max(0, value - 1));
                        return;
                    }
                    if (inside(mouseX, mouseY, plusX, rowY + 4, 18, 18)) {
                        apply(option, Math.min(ArmorSettings.MAX_LEVEL, value + 1));
                        return;
                    }
                }
            }
            rowY += ROW_HEIGHT;
        }
    }

    private void apply(Option option, int value) {
        ItemStack stack = stack(option.armorSlot);
        if (stack == null) return;
        ArmorSettings.setValue(stack, option.key, value);
        ModNetwork.INSTANCE.sendToServer(new PacketArmorSetting(option.armorSlot, option.key, value));
        ArmorClientState.refresh(mc.thePlayer);
        if (ArmorSettings.XRAY.equals(option.key) && mc.renderGlobal != null) mc.renderGlobal.loadRenderers();
    }

    private ItemStack stack(int armorSlot) {
        EntityPlayer player = mc.thePlayer;
        return player == null ? null : ArmorSet.get(player, armorSlot);
    }

    private String optionLabel(Option option) {
        return StatCollector.translateToLocal("berlit.armor.option." + option.key.toLowerCase(java.util.Locale.ROOT));
    }

    private static boolean inside(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_B) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private static final class Option {

        int armorSlot;
        String key;
        boolean toggle;
    }
}
