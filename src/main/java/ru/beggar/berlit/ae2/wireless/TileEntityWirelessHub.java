package ru.beggar.berlit.ae2.wireless;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import ru.beggar.berlit.Berlit;
import ru.beggar.berlit.ae2.IBerlitInfiniteGrid;

/** Central wireless hub. It accepts any number of connector links and merges all of their grids. */
public class TileEntityWirelessHub extends TileEntityWirelessEndpoint {

    public static final int CHANNEL_CAPACITY = IBerlitInfiniteGrid.CHANNEL_LIMIT;

    /** Rows shown per page in the hub GUI. The server pages the list with this exact size. */
    public static final int GUI_PAGE_SIZE = 6;

    public static final class LinkEntry {

        public int dim;
        public int x;
        public int y;
        public int z;
        public String name = "";

        public LinkEntry() {}

        public LinkEntry(int dim, int x, int y, int z, String name) {
            this.dim = dim;
            this.x = x;
            this.y = y;
            this.z = z;
            this.name = name == null ? "" : name;
        }
    }

    private final List<LinkEntry> links = new ArrayList<LinkEntry>();

    @Override
    public int getChannelCapacity() {
        return CHANNEL_CAPACITY;
    }

    @Override
    protected ItemStack getMachineStack() {
        return Berlit.wirelessHub == null ? null : new ItemStack(Berlit.wirelessHub);
    }

    @Override
    protected void onLinkTick() {
        WirelessLinkManager.validateHub(this);
    }

    public List<LinkEntry> getLinks() {
        return this.links;
    }

    public LinkEntry findLink(int dim, int x, int y, int z) {
        for (LinkEntry entry : this.links) {
            if (entry.dim == dim && entry.x == x && entry.y == y && entry.z == z) return entry;
        }
        return null;
    }

    public boolean addOrUpdateConnector(int dim, int x, int y, int z, String name) {
        LinkEntry entry = this.findLink(dim, x, y, z);
        if (entry == null) {
            this.links.add(new LinkEntry(dim, x, y, z, name));
            this.markDirty();
            return true;
        }
        if (name != null && !name.equals(entry.name)) {
            entry.name = name;
            this.markDirty();
            return true;
        }
        return false;
    }

    public boolean removeConnector(int dim, int x, int y, int z) {
        Iterator<LinkEntry> iterator = this.links.iterator();
        while (iterator.hasNext()) {
            LinkEntry entry = iterator.next();
            if (entry.dim == dim && entry.x == x && entry.y == y && entry.z == z) {
                iterator.remove();
                this.markDirty();
                return true;
            }
        }
        return false;
    }

    public boolean updateConnectorName(int dim, int x, int y, int z, String name) {
        LinkEntry entry = this.findLink(dim, x, y, z);
        if (entry == null) return false;
        String cleaned = name == null ? "" : name;
        if (cleaned.equals(entry.name)) return false;
        entry.name = cleaned;
        this.markDirty();
        return true;
    }

    public void clearLinks() {
        if (this.links.isEmpty()) return;
        this.links.clear();
        this.markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.links.clear();
        NBTTagList list = data.getTagList("Links", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            this.links.add(
                new LinkEntry(
                    tag.getInteger("Dim"),
                    tag.getInteger("X"),
                    tag.getInteger("Y"),
                    tag.getInteger("Z"),
                    tag.getString("Name")));
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        NBTTagList list = new NBTTagList();
        for (LinkEntry entry : this.links) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("Dim", entry.dim);
            tag.setInteger("X", entry.x);
            tag.setInteger("Y", entry.y);
            tag.setInteger("Z", entry.z);
            tag.setString("Name", entry.name == null ? "" : entry.name);
            list.appendTag(tag);
        }
        data.setTag("Links", list);
    }
}
