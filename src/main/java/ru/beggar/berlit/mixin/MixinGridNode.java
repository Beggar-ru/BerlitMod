package ru.beggar.berlit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import appeng.api.networking.IGrid;
import appeng.me.GridNode;
import ru.beggar.berlit.ae2.IBerlitInfiniteGrid;

/** Gives every node of a Berlit-controller grid the huge channel budget. */
@Mixin(value = GridNode.class, remap = false)
public abstract class MixinGridNode {

    @Shadow
    public abstract IGrid getGrid();

    @Inject(method = "getMaxChannels", at = @At("HEAD"), cancellable = true, remap = false)
    private void berlit$maxChannels(CallbackInfoReturnable<Integer> callback) {
        IGrid grid = getGrid();
        if (grid instanceof IBerlitInfiniteGrid && ((IBerlitInfiniteGrid) grid).berlit$isInfinite()) {
            callback.setReturnValue(IBerlitInfiniteGrid.CHANNEL_LIMIT);
        }
    }
}
