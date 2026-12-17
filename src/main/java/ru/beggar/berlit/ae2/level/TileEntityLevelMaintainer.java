package ru.beggar.berlit.ae2.level;

import java.util.EnumSet;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

import com.google.common.collect.ImmutableSet;

import appeng.api.AEApi;
import appeng.api.config.Actionable;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridBlock;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingCPU;
import appeng.api.networking.crafting.ICraftingGrid;
import appeng.api.networking.crafting.ICraftingJob;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.api.networking.security.BaseActionSource;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.MachineSource;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.api.util.AECableType;
import appeng.api.util.AEColor;
import appeng.api.util.DimensionalCoord;
import ru.beggar.berlit.Berlit;

/**
 * ME level maintainer: keeps up to ten configured items at a requested stock level by submitting
 * normal AE2 autocrafting jobs for the missing amount.
 */
public class TileEntityLevelMaintainer extends TileEntity implements IGridHost, IActionHost, ICraftingRequester {

    public static final int SLOTS = 10;
    public static final int MAX_TARGET = 1000000;

    private static final int CHECK_INTERVAL = 10;
    private static final int RETRY_INTERVAL = 100;
    private static final int RETRY_CPU_INTERVAL = 20;

    private IGridNode node;
    private final ItemStack[] items = new ItemStack[SLOTS];
    private final int[] targets = new int[SLOTS];
    private final boolean[] enabled = new boolean[SLOTS];
    private final ICraftingLink[] links = new ICraftingLink[SLOTS];
    @SuppressWarnings("unchecked")
    private final Future<ICraftingJob>[] jobs = new Future[SLOTS];
    private final long[] retryAt = new long[SLOTS];
    private long ticks;
    private int checkCounter;

    private IGridNode getNode() {
        if (worldObj != null && worldObj.isRemote) return null;
        if (node == null) {
            node = AEApi.instance()
                .createGridNode(new GridBlock());
        }
        return node;
    }

    @Override
    public IGridNode getGridNode(ForgeDirection dir) {
        return getNode();
    }

    @Override
    public IGridNode getActionableNode() {
        return getNode();
    }

    @Override
    public AECableType getCableConnectionType(ForgeDirection dir) {
        return AECableType.SMART;
    }

    @Override
    public void securityBreak() {}

    @Override
    public void validate() {
        super.validate();
        if (worldObj != null && !worldObj.isRemote) {
            getNode().updateState();
        }
    }

    @Override
    public void invalidate() {
        if (node != null) {
            node.destroy();
            node = null;
        }
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        if (node != null) {
            node.destroy();
            node = null;
        }
        super.onChunkUnload();
    }

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote) return;
        this.ticks++;
        if (++this.checkCounter >= CHECK_INTERVAL) {
            this.checkCounter = 0;
            this.maintainLevels();
        }
    }

    private void maintainLevels() {
        final IGridNode gridNode = this.getNode();
        if (gridNode == null) return;
        final IGrid grid = gridNode.getGrid();
        if (grid == null || !gridNode.isActive()) return;

        final IStorageGrid storage = grid.getCache(IStorageGrid.class);
        final ICraftingGrid crafting = grid.getCache(ICraftingGrid.class);
        if (storage == null || crafting == null) return;
        final IMEMonitor<IAEItemStack> inventory = storage.getItemInventory();
        if (inventory == null) return;

        final IItemList<IAEItemStack> storedList = inventory.getStorageList();
        if (storedList == null) return;
        final BaseActionSource source = new MachineSource(this);
        boolean hasFreeCpu = false;
        for (ICraftingCPU cpu : crafting.getCpus()) {
            if (!cpu.isBusy()) {
                hasFreeCpu = true;
                break;
            }
        }

        for (int slot = 0; slot < SLOTS; slot++) {
            if (this.links[slot] != null && (this.links[slot].isDone() || this.links[slot].isCanceled())) {
                this.links[slot] = null;
                this.markDirty();
            }
            if (this.links[slot] != null) continue;

            if (this.jobs[slot] != null) {
                if (!this.jobs[slot].isDone()) continue;
                ICraftingJob job = null;
                try {
                    job = this.jobs[slot].get();
                } catch (InterruptedException ignored) {
                    // Retry later.
                } catch (ExecutionException ignored) {
                    // Retry later.
                }
                this.jobs[slot] = null;
                if (job == null || job.isSimulation()) {
                    this.retryAt[slot] = this.ticks + RETRY_INTERVAL;
                    continue;
                }
                ICraftingLink link = null;
                try {
                    link = crafting.submitJob(job, this, null, false, source);
                } catch (RuntimeException ignored) {
                    // Treat it as "no CPU available" and retry later.
                }
                if (link != null) {
                    this.links[slot] = link;
                    this.markDirty();
                } else {
                    this.retryAt[slot] = this.ticks + RETRY_CPU_INTERVAL;
                }
                continue;
            }

            if (!this.enabled[slot] || this.targets[slot] <= 0 || this.items[slot] == null) continue;
            if (this.retryAt[slot] > this.ticks) continue;

            final IAEItemStack key = AEApi.instance()
                .storage()
                .createItemStack(this.items[slot]);
            if (key == null) continue;
            final IAEItemStack stored = storedList.findPrecise(key);
            final long have = stored == null ? 0L : stored.getStackSize();
            if (have >= this.targets[slot]) continue;
            if (crafting.isRequesting(key)) continue;
            if (crafting.getCraftingFor(key, null, 0, this.worldObj)
                .isEmpty()) {
                this.retryAt[slot] = this.ticks + RETRY_INTERVAL;
                continue;
            }
            if (!hasFreeCpu) continue;

            final IAEItemStack request = key.copy();
            request.setStackSize((long) this.targets[slot] - have);
            try {
                this.jobs[slot] = crafting.beginCraftingJob(this.worldObj, grid, source, request, null);
            } catch (RuntimeException ignored) {
                this.retryAt[slot] = this.ticks + RETRY_INTERVAL;
            }
        }
    }

    @Override
    public ImmutableSet<ICraftingLink> getRequestedJobs() {
        final ImmutableSet.Builder<ICraftingLink> builder = ImmutableSet.builder();
        for (ICraftingLink link : this.links) {
            if (link != null) builder.add(link);
        }
        return builder.build();
    }

    @Override
    public IAEItemStack injectCraftedItems(ICraftingLink link, IAEItemStack what, Actionable mode) {
        if (what == null || this.worldObj == null || this.worldObj.isRemote) return what;
        final IGridNode gridNode = this.getNode();
        final IGrid grid = gridNode == null ? null : gridNode.getGrid();
        if (grid == null) return what;
        final IStorageGrid storage = grid.getCache(IStorageGrid.class);
        if (storage == null) return what;
        final IMEMonitor<IAEItemStack> inventory = storage.getItemInventory();
        if (inventory == null) return what;
        return inventory.injectItems(what, mode, new MachineSource(this));
    }

    @Override
    public void jobStateChange(ICraftingLink link) {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (this.links[slot] == link) {
                this.links[slot] = null;
                this.markDirty();
                return;
            }
        }
    }

    public ItemStack getSlotItem(int slot) {
        if (slot < 0 || slot >= SLOTS || this.items[slot] == null) return null;
        return this.items[slot].copy();
    }

    public int getTarget(int slot) {
        return slot < 0 || slot >= SLOTS ? 0 : this.targets[slot];
    }

    public boolean isSlotEnabled(int slot) {
        return slot >= 0 && slot < SLOTS && this.enabled[slot];
    }

    /** Replaces one slot's configuration. Any running job for that slot is cancelled. */
    public void setSlot(int slot, ItemStack stack, int target, boolean enabled) {
        if (slot < 0 || slot >= SLOTS) return;
        ItemStack normalized = null;
        if (stack != null && stack.getItem() != null) {
            normalized = stack.copy();
            normalized.stackSize = 1;
        }
        final int clampedTarget = Math.max(0, Math.min(MAX_TARGET, target));
        final boolean sameItem = ItemStack.areItemStacksEqual(this.items[slot], normalized);
        if (sameItem && this.targets[slot] == clampedTarget && this.enabled[slot] == enabled) return;

        this.cancelSlot(slot);
        this.items[slot] = normalized;
        this.targets[slot] = clampedTarget;
        this.enabled[slot] = enabled;
        this.retryAt[slot] = 0;
        this.markDirty();
    }

    /** Cancels every pending calculation and crafting job, used when the block is removed. */
    public void cancelAllCrafting() {
        for (int slot = 0; slot < SLOTS; slot++) {
            this.cancelSlot(slot);
        }
        this.markDirty();
    }

    private void cancelSlot(int slot) {
        if (this.jobs[slot] != null) {
            this.jobs[slot].cancel(true);
            this.jobs[slot] = null;
        }
        if (this.links[slot] != null) {
            this.links[slot].cancel();
            this.links[slot] = null;
        }
        this.retryAt[slot] = 0;
    }

    public boolean isUseableByPlayer(EntityPlayer player) {
        return this.worldObj != null && this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) == this
            && player.getDistanceSq(this.xCoord + 0.5D, this.yCoord + 0.5D, this.zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void readFromNBT(NBTTagCompound data) {
        super.readFromNBT(data);

        final NBTTagList itemList = data.getTagList("Items", 10);
        for (int i = 0; i < SLOTS; i++) {
            this.items[i] = i < itemList.tagCount() ? ItemStack.loadItemStackFromNBT(itemList.getCompoundTagAt(i))
                : null;
            if (this.items[i] != null) {
                this.items[i] = this.items[i].copy();
                this.items[i].stackSize = 1;
            }
        }

        final int[] targetArray = data.getIntArray("Targets");
        final int[] enabledArray = data.getIntArray("Enabled");
        for (int i = 0; i < SLOTS; i++) {
            this.targets[i] = i < targetArray.length ? targetArray[i] : 0;
            this.enabled[i] = i < enabledArray.length && enabledArray[i] != 0;
            this.jobs[i] = null;
            this.links[i] = null;
            if (data.hasKey("Link" + i)) {
                final NBTTagCompound linkTag = data.getCompoundTag("Link" + i);
                if (!linkTag.hasNoTags()) {
                    this.links[i] = AEApi.instance()
                        .storage()
                        .loadCraftingLink(linkTag, this);
                }
            }
            this.retryAt[i] = 0;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound data) {
        super.writeToNBT(data);

        final NBTTagList itemList = new NBTTagList();
        for (int i = 0; i < SLOTS; i++) {
            final NBTTagCompound tag = new NBTTagCompound();
            if (this.items[i] != null) this.items[i].writeToNBT(tag);
            itemList.appendTag(tag);
            if (this.links[i] != null) {
                final NBTTagCompound linkTag = new NBTTagCompound();
                this.links[i].writeToNBT(linkTag);
                data.setTag("Link" + i, linkTag);
            }
        }
        data.setTag("Items", itemList);
        data.setIntArray("Targets", this.targets);
        final int[] enabledArray = new int[SLOTS];
        for (int i = 0; i < SLOTS; i++) {
            enabledArray[i] = this.enabled[i] ? 1 : 0;
        }
        data.setIntArray("Enabled", enabledArray);
    }

    private final class GridBlock implements IGridBlock {

        @Override
        public double getIdlePowerUsage() {
            return 1.0D;
        }

        @Override
        public EnumSet<GridFlags> getFlags() {
            return EnumSet.of(GridFlags.REQUIRE_CHANNEL);
        }

        @Override
        public boolean isWorldAccessible() {
            return true;
        }

        @Override
        public DimensionalCoord getLocation() {
            return new DimensionalCoord(TileEntityLevelMaintainer.this);
        }

        @Override
        public AEColor getGridColor() {
            return AEColor.Transparent;
        }

        @Override
        public void onGridNotification(appeng.api.networking.GridNotification notification) {}

        @Override
        public void setNetworkStatus(IGrid grid, int channelsInUse) {}

        @Override
        public EnumSet<ForgeDirection> getConnectableSides() {
            return EnumSet.allOf(ForgeDirection.class);
        }

        @Override
        public IGridHost getMachine() {
            return TileEntityLevelMaintainer.this;
        }

        @Override
        public void gridChanged() {}

        @Override
        public ItemStack getMachineRepresentation() {
            return Berlit.levelMaintainer == null ? null : new ItemStack(Berlit.levelMaintainer);
        }
    }
}
