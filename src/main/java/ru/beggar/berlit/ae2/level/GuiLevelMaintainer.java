package ru.beggar.berlit.ae2.level;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import ru.beggar.berlit.gui.GuiKit;
import ru.beggar.berlit.gui.GuiTheme;
import ru.beggar.berlit.gui.ThemedButton;
import ru.beggar.berlit.network.ModNetwork;
import ru.beggar.berlit.network.PacketLevelMaintainerRequest;
import ru.beggar.berlit.network.PacketLevelMaintainerSet;

/** Berlit-styled screen for the ME level maintainer. */
public class GuiLevelMaintainer extends GuiScreen {

    private static final int WIDTH = 280;
    private static final int HEIGHT = 210;
    private static final int ROW_START = 40;
    private static final int ROW_HEIGHT = 28;
    private static final int COLUMN_WIDTH = 140;
    private static final int LEFT = 10;
    private static final int SLOT_SIZE = 18;

    private final int tileX;
    private final int tileY;
    private final int tileZ;

    private final ItemStack[] items = new ItemStack[TileEntityLevelMaintainer.SLOTS];
    private final int[] targets = new int[TileEntityLevelMaintainer.SLOTS];
    private final boolean[] enabled = new boolean[TileEntityLevelMaintainer.SLOTS];
    private final GuiTextField[] fields = new GuiTextField[TileEntityLevelMaintainer.SLOTS];

    private int panelX;
    private int panelY;
    private boolean receivedSync;

    public GuiLevelMaintainer(int x, int y, int z) {
        this.tileX = x;
        this.tileY = y;
        this.tileZ = z;
    }

    public boolean matches(int x, int y, int z) {
        return this.tileX == x && this.tileY == y && this.tileZ == z;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        this.panelX = (this.width - WIDTH) / 2;
        this.panelY = (this.height - HEIGHT) / 2;

        final String[] oldText = new String[TileEntityLevelMaintainer.SLOTS];
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            oldText[i] = this.fields[i] == null ? "" : this.fields[i].getText();
        }

        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            final int column = i / 5;
            final int row = i % 5;
            final int slotX = this.panelX + LEFT + column * COLUMN_WIDTH;
            final int slotY = this.panelY + ROW_START + row * ROW_HEIGHT;

            GuiTextField field = new GuiTextField(this.fontRendererObj, slotX + 22, slotY + 1, 44, 16);
            field.setMaxStringLength(9);
            field.setTextColor(GuiTheme.TEXT);
            field.setDisabledTextColour(GuiTheme.TEXT_DISABLED);
            if (oldText[i].isEmpty()) {
                if (this.targets[i] > 0) field.setText(Integer.toString(this.targets[i]));
            } else {
                field.setText(oldText[i]);
            }
            this.fields[i] = field;

            final LevelToggleButton toggle = new LevelToggleButton(i, slotX + 70, slotY, 48, 18, this.enabled[i]);
            toggle.enabled = this.receivedSync;
            this.buttonList.add(toggle);
        }

        this.buttonList.add(
            new ThemedButton(
                TileEntityLevelMaintainer.SLOTS,
                this.panelX + WIDTH - 70,
                this.panelY + HEIGHT - 24,
                60,
                18,
                StatCollector.translateToLocal("berlit.gui.level_maintainer.close")));

        if (!this.receivedSync) {
            ModNetwork.INSTANCE.sendToServer(new PacketLevelMaintainerRequest(this.tileX, this.tileY, this.tileZ));
        }
    }

    private int slotAt(int mouseX, int mouseY) {
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            final int column = i / 5;
            final int row = i % 5;
            final int slotX = this.panelX + LEFT + column * COLUMN_WIDTH;
            final int slotY = this.panelY + ROW_START + row * ROW_HEIGHT;
            if (mouseX >= slotX && mouseX < slotX + SLOT_SIZE && mouseY >= slotY && mouseY < slotY + SLOT_SIZE) {
                return i;
            }
        }
        return -1;
    }

    private int getFocusedField() {
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            if (this.fields[i] != null && this.fields[i].isFocused()) return i;
        }
        return -1;
    }

    private void commitField(int slot) {
        if (this.fields[slot] == null) return;
        final String text = this.fields[slot].getText()
            .trim();
        int value;
        if (text.isEmpty()) {
            value = 0;
        } else {
            try {
                value = Integer.parseInt(text);
            } catch (NumberFormatException ignored) {
                value = this.targets[slot];
            }
        }
        value = Math.max(0, Math.min(TileEntityLevelMaintainer.MAX_TARGET, value));
        if (value != this.targets[slot]) {
            this.targets[slot] = value;
            this.sendSlot(slot);
        }
        this.fields[slot].setText(value > 0 ? Integer.toString(value) : "");
    }

    private void commitFocusedField() {
        final int focused = this.getFocusedField();
        if (focused >= 0) {
            this.commitField(focused);
            this.fields[focused].setFocused(false);
        }
    }

    private void sendSlot(int slot) {
        ModNetwork.INSTANCE.sendToServer(
            new PacketLevelMaintainerSet(
                this.tileX,
                this.tileY,
                this.tileZ,
                slot,
                this.items[slot],
                this.targets[slot],
                this.enabled[slot]));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id >= 0 && button.id < TileEntityLevelMaintainer.SLOTS) {
            final int slot = button.id;
            this.enabled[slot] = !this.enabled[slot];
            if (button instanceof LevelToggleButton) {
                ((LevelToggleButton) button).setOn(this.enabled[slot]);
            }
            this.sendSlot(slot);
        } else if (button.id == TileEntityLevelMaintainer.SLOTS) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (!this.receivedSync) {
            super.keyTyped(typedChar, keyCode);
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.commitFocusedField();
            super.keyTyped(typedChar, keyCode);
            return;
        }
        final int focused = this.getFocusedField();
        if (focused >= 0) {
            if (keyCode == Keyboard.KEY_RETURN) {
                this.commitField(focused);
                this.fields[focused].setFocused(false);
                return;
            }
            final boolean control = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)
                || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
            if (Character.isDigit(typedChar) || control
                || keyCode == Keyboard.KEY_BACK
                || keyCode == Keyboard.KEY_DELETE
                || keyCode == Keyboard.KEY_LEFT
                || keyCode == Keyboard.KEY_RIGHT
                || keyCode == Keyboard.KEY_HOME
                || keyCode == Keyboard.KEY_END) {
                this.fields[focused].textboxKeyTyped(typedChar, keyCode);
            }
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        if (!this.receivedSync) {
            super.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (button == 0 || button == 1) {
            for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
                final GuiTextField field = this.fields[i];
                if (field != null && mouseX >= field.xPosition
                    && mouseX < field.xPosition + field.width
                    && mouseY >= field.yPosition
                    && mouseY < field.yPosition + field.height) {
                    final int previous = this.getFocusedField();
                    if (previous >= 0 && previous != i) {
                        this.commitField(previous);
                        this.fields[previous].setFocused(false);
                    }
                    for (int j = 0; j < TileEntityLevelMaintainer.SLOTS; j++) {
                        if (this.fields[j] != null) this.fields[j].setFocused(j == i);
                    }
                    field.mouseClicked(mouseX, mouseY, button);
                    return;
                }
            }
            this.commitFocusedField();

            final int slot = this.slotAt(mouseX, mouseY);
            if (slot >= 0) {
                final ItemStack held = this.mc.thePlayer == null ? null : this.mc.thePlayer.getHeldItem();
                if (held != null) {
                    final ItemStack copy = held.copy();
                    copy.stackSize = 1;
                    this.items[slot] = copy;
                } else {
                    this.items[slot] = null;
                }
                this.sendSlot(slot);
                return;
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onGuiClosed() {
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            this.commitField(i);
        }
        super.onGuiClosed();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        for (GuiTextField field : this.fields) {
            if (field != null) field.updateCursorCounter();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        drawRect(this.panelX, this.panelY, this.panelX + WIDTH, this.panelY + HEIGHT, GuiTheme.PANEL_BOTTOM);
        drawRect(this.panelX, this.panelY, this.panelX + WIDTH, this.panelY + 1, GuiTheme.FRAME_LIGHT);
        drawRect(
            this.panelX,
            this.panelY + HEIGHT - 1,
            this.panelX + WIDTH,
            this.panelY + HEIGHT,
            GuiTheme.FRAME_LIGHT);
        drawRect(this.panelX, this.panelY, this.panelX + 1, this.panelY + HEIGHT, GuiTheme.FRAME_LIGHT);
        drawRect(this.panelX + WIDTH - 1, this.panelY, this.panelX + WIDTH, this.panelY + HEIGHT, GuiTheme.FRAME_LIGHT);

        this.fontRendererObj.drawString(
            StatCollector.translateToLocal("berlit.gui.level_maintainer.title"),
            this.panelX + 10,
            this.panelY + 7,
            GuiTheme.TITLE);
        this.fontRendererObj.drawString(
            StatCollector.translateToLocal("berlit.gui.level_maintainer.hint"),
            this.panelX + 10,
            this.panelY + 20,
            GuiTheme.TEXT_DISABLED);
        if (!this.receivedSync) {
            this.drawCenteredString(
                this.fontRendererObj,
                StatCollector.translateToLocal("berlit.gui.level_maintainer.loading"),
                this.panelX + WIDTH / 2,
                this.panelY + 95,
                GuiTheme.ACCENT);
        }
        drawRect(this.panelX + 10, this.panelY + 32, this.panelX + WIDTH - 10, this.panelY + 33, GuiTheme.FRAME_BORDER);
        drawRect(this.panelX + 10, this.panelY + 33, this.panelX + WIDTH - 10, this.panelY + 34, GuiTheme.FRAME_RULE);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager()
            .bindTexture(GuiKit.KIT);
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            final int column = i / 5;
            final int row = i % 5;
            final int slotX = this.panelX + LEFT + column * COLUMN_WIDTH;
            final int slotY = this.panelY + ROW_START + row * ROW_HEIGHT;
            GuiKit.CELL.drawSprite(this.zLevel, slotX, slotY, SLOT_SIZE, SLOT_SIZE);
            drawRect(slotX + 21, slotY, slotX + 68, slotY + 18, GuiTheme.BAR_TROUGH);
            drawRect(slotX + 21, slotY, slotX + 68, slotY + 1, GuiTheme.BAR_EDGE);
        }

        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            final ItemStack stack = this.items[i];
            if (stack == null) continue;
            final int column = i / 5;
            final int row = i % 5;
            final int slotX = this.panelX + LEFT + column * COLUMN_WIDTH;
            final int slotY = this.panelY + ROW_START + row * ROW_HEIGHT;
            RenderItem.getInstance()
                .renderItemAndEffectIntoGUI(
                    this.fontRendererObj,
                    this.mc.getTextureManager(),
                    stack,
                    slotX + 1,
                    slotY + 1);
        }
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            final GuiTextField field = this.fields[i];
            if (field == null) continue;
            field.drawTextBox();
            if (field.getText()
                .isEmpty() && !field.isFocused()) {
                this.fontRendererObj.drawString("0", field.xPosition + 3, field.yPosition + 4, GuiTheme.TEXT_DISABLED);
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /** Called by {@link ru.beggar.berlit.network.PacketLevelMaintainerSync.Handler}. */
    public void applySync(ItemStack[] syncedItems, int[] syncedTargets, boolean[] syncedEnabled) {
        for (int i = 0; i < TileEntityLevelMaintainer.SLOTS; i++) {
            this.items[i] = i < syncedItems.length && syncedItems[i] != null ? syncedItems[i].copy() : null;
            if (this.items[i] != null) this.items[i].stackSize = 1;
            this.targets[i] = i < syncedTargets.length ? syncedTargets[i] : 0;
            this.enabled[i] = i < syncedEnabled.length && syncedEnabled[i];
            if (this.fields[i] != null && !this.fields[i].isFocused()) {
                this.fields[i].setText(this.targets[i] > 0 ? Integer.toString(this.targets[i]) : "");
            }
        }
        for (Object object : this.buttonList) {
            final GuiButton button = (GuiButton) object;
            if (button.id >= 0 && button.id < TileEntityLevelMaintainer.SLOTS && button instanceof LevelToggleButton) {
                button.enabled = true;
                ((LevelToggleButton) button).setOn(this.enabled[button.id]);
            }
        }
        this.receivedSync = true;
    }

    private static final class LevelToggleButton extends GuiButton {

        private boolean on;

        private LevelToggleButton(int id, int x, int y, int width, int height, boolean on) {
            super(id, x, y, width, height, "");
            this.on = on;
            this.updateLabel();
        }

        private void setOn(boolean on) {
            this.on = on;
            this.updateLabel();
        }

        private void updateLabel() {
            this.displayString = StatCollector
                .translateToLocal(this.on ? "berlit.gui.level_maintainer.on" : "berlit.gui.level_maintainer.off");
        }

        @Override
        public void drawButton(Minecraft mc, int mouseX, int mouseY) {
            if (!this.visible) return;
            final boolean hovered = this.enabled && mouseX >= this.xPosition
                && mouseY >= this.yPosition
                && mouseX < this.xPosition + this.width
                && mouseY < this.yPosition + this.height;
            final int fill = !this.enabled ? 0xFF23272F : this.on ? 0xFF2C5A57 : hovered ? 0xFF3F4A5C : 0xFF323A48;
            final int border = !this.enabled ? GuiTheme.BUTTON_BORDER
                : this.on ? GuiTheme.ACCENT : hovered ? GuiTheme.FRAME_LIGHT : GuiTheme.BUTTON_BORDER;
            drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + this.height, fill);
            drawRect(this.xPosition, this.yPosition, this.xPosition + this.width, this.yPosition + 1, border);
            drawRect(
                this.xPosition,
                this.yPosition + this.height - 1,
                this.xPosition + this.width,
                this.yPosition + this.height,
                border);
            drawRect(this.xPosition, this.yPosition, this.xPosition + 1, this.yPosition + this.height, border);
            drawRect(
                this.xPosition + this.width - 1,
                this.yPosition,
                this.xPosition + this.width,
                this.yPosition + this.height,
                border);
            drawCenteredString(
                mc.fontRenderer,
                this.displayString,
                this.xPosition + this.width / 2,
                this.yPosition + (this.height - 8) / 2 + 1,
                this.enabled ? GuiTheme.TEXT : GuiTheme.TEXT_DISABLED);
        }
    }
}
