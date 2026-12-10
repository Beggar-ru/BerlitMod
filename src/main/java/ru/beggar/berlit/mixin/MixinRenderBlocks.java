package ru.beggar.berlit.mixin;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ru.beggar.berlit.client.ArmorClientState;

/** X-ray mode of the full infinity set: skip the usual opaque terrain around ores. */
@Mixin(RenderBlocks.class)
public class MixinRenderBlocks {

    @Inject(method = "renderBlockByRenderType", at = @At("HEAD"), cancellable = true)
    private void berlit$xray(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> callback) {
        if (ArmorClientState.isXrayActive() && ArmorClientState.shouldHide(block)) {
            callback.setReturnValue(false);
        }
    }
}
