package ru.beggar.berlit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import appeng.me.Grid;
import appeng.me.GridNode;
import ru.beggar.berlit.ae2.IBerlitInfiniteGrid;
import ru.beggar.berlit.ae2.TileEntityBerlitController;

/** Marks a grid that contains a Berlit controller so channel limits can be lifted for that grid only. */
@Mixin(value = Grid.class, remap = false)
public abstract class MixinGrid implements IBerlitInfiniteGrid {

    @Unique
    private boolean berlit$infinite;

    @Shadow
    private GridNode pivot;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void berlit$init(CallbackInfo callback) {
        if (pivot != null && pivot.getMachine() instanceof TileEntityBerlitController) {
            berlit$infinite = true;
        }
    }

    @Inject(method = "add", at = @At("TAIL"), remap = false)
    private void berlit$add(GridNode node, CallbackInfo callback) {
        if (node != null && node.getMachine() instanceof TileEntityBerlitController) {
            berlit$infinite = true;
        }
    }

    @Inject(method = "remove", at = @At("TAIL"), remap = false)
    private void berlit$remove(GridNode node, CallbackInfo callback) {
        if (!((Grid) (Object) this).getMachines(TileEntityBerlitController.class)
            .isEmpty()) return;
        berlit$infinite = false;
    }

    @Override
    public boolean berlit$isInfinite() {
        return berlit$infinite;
    }
}
