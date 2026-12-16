package ru.beggar.berlit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import appeng.api.networking.GridFlags;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.api.networking.events.MENetworkChannelsChanged;
import appeng.me.GridConnection;
import appeng.me.GridNode;
import appeng.me.pathfinding.IPathItem;
import ru.beggar.berlit.ae2.IBerlitInfiniteGrid;
import ru.beggar.berlit.ae2.channel.IBerlitChannelLimit;

/**
 * Wide channel accounting for Berlit grids and Berlit cables.
 *
 * <p>
 * AE2 stores the used channel count of a connection in a single byte, which is enough for its
 * 8/32 channel cables. The Berlit cables go up to 4096 channels, so the count is kept in dedicated
 * int fields. Every channel-carrying node on the route is still checked by {@code GridNode}, and the
 * connection itself allows as many channels as its most capable endpoint while the Berlit-controller
 * grid keeps its network-wide limit.
 * </p>
 */
@Mixin(value = GridConnection.class, remap = false)
public abstract class MixinGridConnection {

    @Shadow
    private GridNode sideA;

    @Shadow
    private GridNode sideB;

    @Unique
    private int berlit$usedChannels;

    @Unique
    private int berlit$lastUsedChannels;

    @Inject(method = "setControllerRoute", at = @At("HEAD"), remap = false)
    private void berlit$resetChannels(IPathItem fast, boolean zeroOut, CallbackInfo callback) {
        if (zeroOut) {
            this.berlit$usedChannels = 0;
        }
    }

    @Inject(method = "incrementChannelCount", at = @At("HEAD"), remap = false)
    private void berlit$incrementChannels(int channels, CallbackInfo callback) {
        this.berlit$usedChannels += channels;
    }

    @Inject(method = "canSupportMoreChannels", at = @At("HEAD"), cancellable = true, remap = false)
    private void berlit$canSupportMoreChannels(CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(this.berlit$usedChannels < this.berlit$connectionCapacity());
    }

    @Inject(method = "getUsedChannels", at = @At("HEAD"), cancellable = true, remap = false)
    private void berlit$getUsedChannels(CallbackInfoReturnable<Integer> callback) {
        callback.setReturnValue(this.berlit$lastUsedChannels);
    }

    @Inject(method = "finalizeChannels", at = @At("HEAD"), cancellable = true, remap = false)
    private void berlit$finalizeChannels(CallbackInfo callback) {
        callback.cancel();
        if (this.berlit$lastUsedChannels == this.berlit$usedChannels) return;

        this.berlit$lastUsedChannels = this.berlit$usedChannels;
        this.berlit$postChannelsChanged(this.sideA);
        this.berlit$postChannelsChanged(this.sideB);
    }

    @Unique
    private void berlit$postChannelsChanged(GridNode node) {
        if (node == null) return;
        final IGrid grid = node.getGrid();
        if (grid != null) {
            grid.postEventTo(node, new MENetworkChannelsChanged());
        }
    }

    @Unique
    private int berlit$connectionCapacity() {
        if (berlit$isInfinite(this.sideA) || berlit$isInfinite(this.sideB)) {
            return IBerlitInfiniteGrid.CHANNEL_LIMIT;
        }
        return Math.max(1, Math.max(berlit$nodeCapacity(this.sideA), berlit$nodeCapacity(this.sideB)));
    }

    @Unique
    private static boolean berlit$isInfinite(GridNode node) {
        if (node == null) return false;
        final IGrid grid = node.getGrid();
        return grid instanceof IBerlitInfiniteGrid && ((IBerlitInfiniteGrid) grid).berlit$isInfinite();
    }

    @Unique
    private static int berlit$nodeCapacity(GridNode node) {
        if (node == null) return 0;
        final IGridHost machine = node.getMachine();
        if (machine instanceof IBerlitChannelLimit) {
            return ((IBerlitChannelLimit) machine).getChannelCapacity();
        }
        if (node.getFlags()
            .contains(GridFlags.CANNOT_CARRY)) return 0;
        return node.getFlags()
            .contains(GridFlags.DENSE_CAPACITY) ? 32 : 8;
    }
}
