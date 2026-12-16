package ru.beggar.berlit.ae2.wireless;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import ru.beggar.berlit.Berlit;

/** One endpoint of a wireless ME link. Its grid node carries a fixed channel budget. */
public class TileEntityWirelessConnector extends TileEntityWirelessEndpoint {

    public static final int[] CAPACITIES = { 64, 256, 512 };

    public static final int PARTNER_NONE = 0;
    public static final int PARTNER_CONNECTOR = 1;
    public static final int PARTNER_HUB = 2;

    private int tier;
    private String customName = "";
    private int partnerType = PARTNER_NONE;
    private int partnerDim;
    private int partnerX;
    private int partnerY;
    private int partnerZ;

    public TileEntityWirelessConnector() {
        this(0);
    }

    public TileEntityWirelessConnector(int tier) {
        this.tier = Math.max(0, Math.min(CAPACITIES.length - 1, tier));
    }

    public int getTier() {
        return this.tier;
    }

    @Override
    public int getChannelCapacity() {
        return CAPACITIES[this.getTier()];
    }

    @Override
    protected ItemStack getMachineStack() {
        final BlockWirelessConnector[] blocks = Berlit.wirelessConnectors;
        if (blocks == null || this.getTier() >= blocks.length) return null;
        return new ItemStack(blocks[this.getTier()]);
    }

    @Override
    protected void onLinkTick() {
        WirelessLinkManager.validateConnector(this);
    }

    public String getCustomName() {
        return this.customName == null ? "" : this.customName;
    }

    public void setCustomName(String name) {
        String cleaned = name == null ? "" : name.trim();
        if (cleaned.length() > 32) cleaned = cleaned.substring(0, 32);
        if (cleaned.equals(this.customName)) return;
        this.customName = cleaned;
        this.markDirty();
    }

    public int getPartnerType() {
        return this.partnerType;
    }

    public boolean hasPartner() {
        return this.partnerType != PARTNER_NONE;
    }

    public boolean isPartnerHub() {
        return this.partnerType == PARTNER_HUB;
    }

    public int getPartnerDim() {
        return this.partnerDim;
    }

    public int getPartnerX() {
        return this.partnerX;
    }

    public int getPartnerY() {
        return this.partnerY;
    }

    public int getPartnerZ() {
        return this.partnerZ;
    }

    public boolean isPartnerAt(int dim, int x, int y, int z) {
        return this.partnerType != PARTNER_NONE && this.partnerDim == dim
            && this.partnerX == x
            && this.partnerY == y
            && this.partnerZ == z;
    }

    public void setPartner(int type, int dim, int x, int y, int z) {
        this.partnerType = type;
        this.partnerDim = dim;
        this.partnerX = x;
        this.partnerY = y;
        this.partnerZ = z;
        this.markDirty();
    }

    public void clearPartner() {
        if (this.partnerType == PARTNER_NONE) return;
        this.partnerType = PARTNER_NONE;
        this.partnerDim = 0;
        this.partnerX = 0;
        this.partnerY = 0;
        this.partnerZ = 0;
        this.markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);
        this.tier = Math.max(0, Math.min(CAPACITIES.length - 1, data.getInteger("Tier")));
        this.customName = data.getString("Name");
        this.partnerType = data.getByte("PartnerType");
        this.partnerDim = data.getInteger("PartnerDim");
        this.partnerX = data.getInteger("PartnerX");
        this.partnerY = data.getInteger("PartnerY");
        this.partnerZ = data.getInteger("PartnerZ");
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);
        data.setInteger("Tier", this.tier);
        data.setString("Name", this.getCustomName());
        data.setByte("PartnerType", (byte) this.partnerType);
        data.setInteger("PartnerDim", this.partnerDim);
        data.setInteger("PartnerX", this.partnerX);
        data.setInteger("PartnerY", this.partnerY);
        data.setInteger("PartnerZ", this.partnerZ);
    }
}
