package ru.beggar.berlit.ae2.wireless;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.StatCollector;

import ru.beggar.berlit.gui.GuiTheme;
import ru.beggar.berlit.gui.ThemedButton;
import ru.beggar.berlit.network.ModNetwork;
import ru.beggar.berlit.network.PacketConnectorName;
import ru.beggar.berlit.network.PacketConnectorSyncRequest;

/** Berlit-styled configuration screen for a wireless connector. */
public class GuiWirelessConnector extends GuiScreen {

    private static final int WIDTH = 244;
    private static final int HEIGHT = 158;

    private final int tileX;
    private final int tileY;
    private final int tileZ;

    private int panelX;
    private int panelY;
    private GuiTextField nameField;
    private boolean receivedSync;

    private int capacity;
    private int partnerType = TileEntityWirelessConnector.PARTNER_NONE;
    private int partnerX;
    private int partnerY;
    private int partnerZ;
    private String partnerName = "";
    private int partnerCapacity;

    public GuiWirelessConnector(int x, int y, int z, int tier) {
        this.tileX = x;
        this.tileY = y;
        this.tileZ = z;
        this.capacity = TileEntityWirelessConnector.CAPACITIES[Math
            .max(0, Math.min(TileEntityWirelessConnector.CAPACITIES.length - 1, tier))];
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

        final String currentName = this.nameField == null ? "" : this.nameField.getText();
        this.nameField = new GuiTextField(this.fontRendererObj, this.panelX + 12, this.panelY + 56, WIDTH - 24, 16);
        this.nameField.setMaxStringLength(32);
        this.nameField.setTextColor(GuiTheme.TEXT);
        this.nameField.setDisabledTextColour(GuiTheme.TEXT_DISABLED);
        this.nameField.setText(currentName);

        this.buttonList.add(
            new ThemedButton(
                0,
                this.panelX + 12,
                this.panelY + HEIGHT - 28,
                70,
                18,
                StatCollector.translateToLocal("berlit.gui.wireless.save")));
        this.buttonList.add(
            new ThemedButton(
                1,
                this.panelX + WIDTH - 82,
                this.panelY + HEIGHT - 28,
                70,
                18,
                StatCollector.translateToLocal("berlit.gui.wireless.close")));

        ModNetwork.INSTANCE.sendToServer(new PacketConnectorSyncRequest(this.tileX, this.tileY, this.tileZ));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            this.sendName();
        } else if (button.id == 1) {
            this.mc.displayGuiScreen(null);
        }
    }

    private void sendName() {
        final String name = this.nameField == null ? ""
            : this.nameField.getText()
                .trim();
        ModNetwork.INSTANCE.sendToServer(new PacketConnectorName(this.tileX, this.tileY, this.tileZ, name));
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (this.nameField != null) this.nameField.updateCursorCounter();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == 28 && this.nameField != null && this.nameField.isFocused()) {
            this.sendName();
            return;
        }
        if (this.nameField != null && this.nameField.textboxKeyTyped(typedChar, keyCode)) return;
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (this.nameField != null) this.nameField.mouseClicked(mouseX, mouseY, button);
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
            StatCollector.translateToLocal("berlit.gui.wireless.connector.title"),
            this.panelX + 10,
            this.panelY + 8,
            GuiTheme.TITLE);

        final String capacityText = StatCollector
            .translateToLocalFormatted("berlit.gui.wireless.connector.capacity", this.capacity);
        this.fontRendererObj.drawString(
            capacityText,
            this.panelX + WIDTH - 10 - this.fontRendererObj.getStringWidth(capacityText),
            this.panelY + 8,
            GuiTheme.ACCENT);

        drawRect(this.panelX + 10, this.panelY + 22, this.panelX + WIDTH - 10, this.panelY + 23, GuiTheme.FRAME_BORDER);
        drawRect(this.panelX + 10, this.panelY + 23, this.panelX + WIDTH - 10, this.panelY + 24, GuiTheme.FRAME_RULE);

        this.fontRendererObj.drawString(
            StatCollector.translateToLocal("berlit.gui.wireless.connector.name"),
            this.panelX + 12,
            this.panelY + 42,
            GuiTheme.TEXT);

        drawRect(this.panelX + 11, this.panelY + 55, this.panelX + WIDTH - 11, this.panelY + 73, GuiTheme.BAR_TROUGH);
        drawRect(this.panelX + 11, this.panelY + 55, this.panelX + WIDTH - 11, this.panelY + 56, GuiTheme.BAR_EDGE);
        this.nameField.drawTextBox();
        if (this.nameField.getText()
            .isEmpty() && !this.nameField.isFocused()) {
            this.fontRendererObj.drawString(
                StatCollector.translateToLocal("berlit.gui.wireless.connector.name_hint"),
                this.panelX + 16,
                this.panelY + 60,
                GuiTheme.TEXT_DISABLED);
        }

        this.drawLinkStatus();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawLinkStatus() {
        int y = this.panelY + 86;
        if (!this.receivedSync) {
            this.fontRendererObj.drawString(
                StatCollector.translateToLocal("berlit.gui.wireless.connector.loading"),
                this.panelX + 12,
                y,
                GuiTheme.TEXT_DISABLED);
            return;
        }
        if (this.partnerType == TileEntityWirelessConnector.PARTNER_NONE) {
            this.fontRendererObj.drawString(
                StatCollector.translateToLocal("berlit.gui.wireless.connector.unlinked"),
                this.panelX + 12,
                y,
                GuiTheme.TEXT_DISABLED);
            return;
        }

        final String firstLine;
        if (this.partnerType == TileEntityWirelessConnector.PARTNER_HUB) {
            firstLine = StatCollector.translateToLocal("berlit.gui.wireless.connector.linked_to_hub");
        } else {
            final String partnerLabel = this.partnerName == null || this.partnerName.isEmpty()
                ? StatCollector.translateToLocal("berlit.gui.wireless.connector.default_name")
                : this.partnerName;
            firstLine = StatCollector
                .translateToLocalFormatted("berlit.gui.wireless.connector.linked_to_connector", partnerLabel);
        }
        this.fontRendererObj.drawString(firstLine, this.panelX + 12, y, GuiTheme.ACCENT);
        this.fontRendererObj.drawString(
            StatCollector.translateToLocalFormatted(
                "berlit.gui.wireless.connector.coords",
                this.partnerX,
                this.partnerY,
                this.partnerZ),
            this.panelX + 12,
            y + 12,
            GuiTheme.TEXT);
    }

    /** Called by {@link ru.beggar.berlit.network.PacketConnectorSync.Handler}. */
    public void applySync(String name, int capacity, int partnerType, int partnerX, int partnerY, int partnerZ,
        String partnerName, int partnerCapacity) {
        if (!this.receivedSync && this.nameField != null
            && this.nameField.getText()
                .isEmpty()) {
            this.nameField.setText(name == null ? "" : name);
        }
        this.receivedSync = true;
        this.capacity = capacity;
        this.partnerType = partnerType;
        this.partnerX = partnerX;
        this.partnerY = partnerY;
        this.partnerZ = partnerZ;
        this.partnerName = partnerName == null ? "" : partnerName;
        this.partnerCapacity = partnerCapacity;
    }
}
