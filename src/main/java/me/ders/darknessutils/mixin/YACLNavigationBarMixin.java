package me.ders.darknessutils.mixin;

import dev.isxander.yacl3.gui.tab.ScrollableNavigationBar;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.Layout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ScrollableNavigationBar.class)
public abstract class YACLNavigationBarMixin {
    private static final int DARKNESSUTILS$HEADER_HEIGHT = 20;
    private static final int DARKNESSUTILS$NAVIGATION_HEIGHT = 24;

    @ModifyArg(
            method = "arrangeElements(I)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/layouts/Layout;setY(I)V"
            ),
            index = 0
    )
    private int darknessutils$offsetNavigationLayout(int originalY) {
        return originalY + DARKNESSUTILS$HEADER_HEIGHT;
    }

    @Inject(method = "arrangeElements(I)V", at = @At("TAIL"))
    private void darknessutils$moveNavigationBar(int width, CallbackInfo ci) {
        ((AbstractWidget) (Object) this).setY(DARKNESSUTILS$HEADER_HEIGHT);
    }

    @Inject(method = "isMouseOver(DD)Z", at = @At("HEAD"), cancellable = true)
    private void darknessutils$updateMouseArea(
            double mouseX,
            double mouseY,
            CallbackInfoReturnable<Boolean> cir
    ) {
        cir.setReturnValue(
                mouseY >= DARKNESSUTILS$HEADER_HEIGHT
                        && mouseY < DARKNESSUTILS$HEADER_HEIGHT + DARKNESSUTILS$NAVIGATION_HEIGHT
        );
    }
}
