package ru.beggar.berlit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import appeng.api.networking.GridNotification;
import appeng.me.helpers.AENetworkProxy;
import appeng.me.helpers.IGridProxyable;
import ru.beggar.berlit.ae2.cable.IBerlitCable;

/** Lets Berlit cable parts request a block update when their grid connections change. */
@Mixin(value = AENetworkProxy.class, remap = false)
public abstract class MixinAENetworkProxy {

    @Shadow
    private IGridProxyable gp;

    @Inject(method = "onGridNotification", at = @At("TAIL"), remap = false)
    private void berlit$onGridNotification(GridNotification notification, CallbackInfo callback) {
        if (this.gp instanceof IBerlitCable) {
            ((IBerlitCable) this.gp).markForUpdate();
        }
    }
}
