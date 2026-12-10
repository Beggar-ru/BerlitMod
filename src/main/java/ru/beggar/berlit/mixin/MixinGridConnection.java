package ru.beggar.berlit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.me.GridConnection;
import ru.beggar.berlit.ae2.IBerlitInfiniteGrid;

/** Removes AE2's hard 32-channel cap from connections belonging to a Berlit-controller grid. */
@Mixin(value = GridConnection.class, remap = false)
public abstract class MixinGridConnection {

    @Shadow
    public abstract int getUsedChannels();

    @Inject(method = "canSupportMoreChannels", at = @At("HEAD"), cancellable = true, remap = false)
    private void berlit$canSupportMore(CallbackInfoReturnable<Boolean> callback) {
        GridConnection connection = (GridConnection) (Object) this;
        if (berlit$isInfinite(connection.a()) || berlit$isInfinite(connection.b())) {
            callback.setReturnValue(getUsedChannels() < IBerlitInfiniteGrid.CHANNEL_LIMIT);
        }
    }

    private static boolean berlit$isInfinite(IGridNode node) {
        IGrid grid = node == null ? null : node.getGrid();
        return grid instanceof IBerlitInfiniteGrid && ((IBerlitInfiniteGrid) grid).berlit$isInfinite();
    }
}
