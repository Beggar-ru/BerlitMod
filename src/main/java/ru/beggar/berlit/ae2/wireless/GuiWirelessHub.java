package ru.beggar.berlit.ae2.wireless;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;

import ru.beggar.berlit.gui.GuiTheme;
import ru.beggar.berlit.gui.ThemedButton;
import ru.beggar.berlit.network.ModNetwork;
import ru.beggar.berlit.network.PacketHubRequest;

/** Berlit-styled list of connectors paired to a wireless hub. */
public class GuiWirelessHub extends GuiScreen {

    private static final int WIDTH = 270;
    private static final int HEIGHT = 200;
    private static final int ROW_START = 34;
    private static final int ROW_HEIGHT = 22;

    private final int tileX;
    private final int tileY;
    private final int tileZ;

    private int panelX;
    private int panelY;
    private int page;
    private int total;
    private int refreshTimer;
    private List<TileEntityWirelessHub.LinkEntry> entries = new ArrayList<TileEntityWirelessHub.LinkEntry>();

    public GuiWirelessHub(int x, int y, int z) {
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

        this.buttonList.add(
            new ThemedButton(
                0,
                this.panelX + 10,
                this.panelY + HEIGHT - 26,
                56,
                18,
                StatCollector.translateToLocal("berlit.gui.wireless.hub.prev")));
        this.buttonList.add(
            new ThemedButton(
                1,
                this.panelX + 72,
                this.panelY + HEIGHT - 26,
                56,
                18,
                StatCollector.translateToLocal("berlit.gui.wireless.hub.next")));
        this.buttonList.add(
            new ThemedButton(
                2,
                this.panelX + WIDTH - 72,
                this.panelY + HEIGHT - 26,
                62,
                18,
                StatCollector.translateToLocal("berlit.gui.wireless.close")));

        this.requestPage(this.page);
    }

    private void requestPage(int requestedPage) {
        ModNetwork.INSTANCE.sendToServer(new PacketHubRequest(this.tileX, this.tileY, this.tileZ, requestedPage));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0 && this.page > 0) {
            this.page--;
            this.requestPage(this.page);
        } else if (button.id == 1 && this.page + 1 < this.pages()) {
            this.page++;
            this.requestPage(this.page);
        } else if (button.id == 2) {
            this.mc.displayGuiScreen(null);
        }
    }

    private int pages() {
        return Math
            .max(1, (this.total + TileEntityWirelessHub.GUI_PAGE_SIZE - 1) / TileEntityWirelessHub.GUI_PAGE_SIZE);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        if (++this.refreshTimer >= 20) {
            this.refreshTimer = 0;
            this.requestPage(this.page);
        }
        for (Object object : this.buttonList) {
            final GuiButton button = (GuiButton) object;
            if (button.id == 0) button.enabled = this.page > 0;
            if (button.id == 1) button.enabled = this.page + 1 < this.pages();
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
            StatCollector.translateToLocal("berlit.gui.wireless.hub.title"),
            this.panelX + 10,
            this.panelY + 8,
            GuiTheme.TITLE);

        final String pageText = StatCollector
            .translateToLocalFormatted("berlit.gui.wireless.hub.page", this.page + 1, this.pages());
        this.fontRendererObj.drawString(
            pageText,
            this.panelX + WIDTH - 10 - this.fontRendererObj.getStringWidth(pageText),
            this.panelY + 8,
            GuiTheme.TEXT);

        drawRect(this.panelX + 10, this.panelY + 19, this.panelX + WIDTH - 10, this.panelY + 20, GuiTheme.FRAME_BORDER);
        drawRect(this.panelX + 10, this.panelY + 20, this.panelX + WIDTH - 10, this.panelY + 21, GuiTheme.FRAME_RULE);

        this.fontRendererObj.drawString(
            StatCollector.translateToLocalFormatted("berlit.gui.wireless.hub.count", this.total),
            this.panelX + 10,
            this.panelY + 23,
            GuiTheme.TEXT_DISABLED);

        if (this.entries.isEmpty()) {
            this.fontRendererObj.drawString(
                StatCollector.translateToLocal("berlit.gui.wireless.hub.empty"),
                this.panelX + 12,
                this.panelY + ROW_START + 4,
                GuiTheme.TEXT_DISABLED);
        } else {
            for (int i = 0; i < this.entries.size(); i++) {
                final TileEntityWirelessHub.LinkEntry entry = this.entries.get(i);
                final int rowY = this.panelY + ROW_START + i * ROW_HEIGHT;
                final int rowX = this.panelX + 10;
                final int rowWidth = WIDTH - 20;

                drawRect(rowX, rowY, rowX + rowWidth, rowY + ROW_HEIGHT - 2, 0xFF2E3340);
                drawRect(rowX, rowY, rowX + 1, rowY + ROW_HEIGHT - 2, GuiTheme.FRAME_BORDER);

                final String name = entry.name == null || entry.name.isEmpty()
                    ? StatCollector.translateToLocal("berlit.gui.wireless.connector.default_name")
                    : entry.name;
                this.fontRendererObj.drawString(
                    this.fontRendererObj.trimStringToWidth(name, rowWidth - 12),
                    rowX + 5,
                    rowY + 1,
                    GuiTheme.TITLE);

                final String coords = StatCollector
                    .translateToLocalFormatted("berlit.gui.wireless.hub.coords", entry.x, entry.y, entry.z);
                this.fontRendererObj.drawString(
                    this.fontRendererObj.trimStringToWidth(coords, rowWidth - 12),
                    rowX + 5,
                    rowY + 10,
                    GuiTheme.ACCENT);
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /** Called by {@link ru.beggar.berlit.network.PacketHubSync.Handler}. */
    public void applySync(int page, int total, List<TileEntityWirelessHub.LinkEntry> entries) {
        this.page = page;
        this.total = total;
        this.entries = entries == null ? new ArrayList<TileEntityWirelessHub.LinkEntry>() : entries;
    }
}
