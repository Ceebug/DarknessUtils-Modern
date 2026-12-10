package me.ders.darknessutils.mixin;

import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(YACLScreen.class)
public abstract class YACLTabAreaMixin {
    private static final int DARKNESSUTILS$HEADER_HEIGHT = 20;

    @Redirect(
            method = "init()V",
            at = @At(
                    value = "NEW",
                    target = "net/minecraft/client/gui/navigation/ScreenRectangle"
            )
    )
    private ScreenRectangle darknessutils$reserveTitleSpace(int left, int top, int width, int height) {
        return new ScreenRectangle(
                left,
                top + DARKNESSUTILS$HEADER_HEIGHT,
                width,
                height - DARKNESSUTILS$HEADER_HEIGHT
        );
    }
}
