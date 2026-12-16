package ru.beggar.berlit.mixin;

import net.minecraftforge.common.util.ForgeDirection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import appeng.api.implementations.parts.IPartCable;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.me.GridNode;
import appeng.tile.networking.TileController;
import ru.beggar.berlit.ae2.IBerlitInfiniteGrid;
import ru.beggar.berlit.ae2.cable.IBerlitCable;
import ru.beggar.berlit.ae2.channel.IBerlitChannelLimit;

/** Gives every node of a Berlit-controller grid the huge channel budget and applies Berlit cable rules. */
@Mixin(value = GridNode.class, remap = false)
public abstract class MixinGridNode {

    @Shadow
    public abstract IGrid getGrid();

    @Shadow
    public abstract IGridHost getMachine();

    @Inject(method = "getMaxChannels", at = @At("HEAD"), cancellable = true, remap = false)
    private void berlit$maxChannels(CallbackInfoReturnable<Integer> callback) {
        IGridHost machine = getMachine();
        if (machine instanceof IBerlitChannelLimit) {
            // Berlit cables and wireless nodes always keep their own capacity, even on a
            // Berlit-controller grid.
            callback.setReturnValue(((IBerlitChannelLimit) machine).getChannelCapacity());
            return;
        }

        IGrid grid = getGrid();
        if (grid instanceof IBerlitInfiniteGrid && ((IBerlitInfiniteGrid) grid).berlit$isInfinite()) {
            callback.setReturnValue(IBerlitInfiniteGrid.CHANNEL_LIMIT);
        }
    }

    /**
     * The trunk cable only connects to ME controllers (AE2 and Berlit) and to other cables. The check is
     * symmetric: each side of a potential connection must accept the other.
     */
    @Inject(method = "canConnect", at = @At("HEAD"), cancellable = true, remap = false)
    private void berlit$canConnect(GridNode from, ForgeDirection direction, CallbackInfoReturnable<Boolean> callback) {
        IGridHost self = getMachine();
        if (!(self instanceof IBerlitCable) || !((IBerlitCable) self).isTrunkCable()) return;

        IGridHost other = from == null ? null : from.getMachine();
        if (!(other instanceof IPartCable) && !(other instanceof TileController)) {
            callback.setReturnValue(false);
        }
    }
}
