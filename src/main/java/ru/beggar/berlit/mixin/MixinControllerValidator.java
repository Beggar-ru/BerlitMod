package ru.beggar.berlit.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import appeng.me.pathfinding.ControllerValidator;

/** AE2's controller frame is limited to 7 blocks per axis; Berlit's controller allows a 10x10x10 frame. */
@Mixin(value = ControllerValidator.class, remap = false)
public class MixinControllerValidator {

    @ModifyConstant(method = "visitNode", constant = @Constant(intValue = 7), remap = false)
    private int berlit$controllerLimit(int original) {
        return 10;
    }
}
