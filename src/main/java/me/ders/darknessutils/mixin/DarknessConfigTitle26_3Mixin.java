package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import dev.isxander.yacl3.gui.YACLScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(YACLScreen.class)
public abstract class DarknessConfigTitle26_3Mixin {
    @Inject(
            method = "extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V",
            at = @At("TAIL")
    )
    private void darknessutils$renderConfigTitle(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick,
            CallbackInfo ci
    ) {
        Component title = Component.translatable("config.darknessutils.title");
        var font = Minecraft.getInstance().font;
        int x = (Minecraft.getInstance().getWindow().getGuiScaledWidth() - font.width(title)) / 2;
        graphics.text(
                font,
                title,
                x,
                6,
                0xFF000000 | DarknessUtils.CONFIG.themePrimaryColor,
                false
        );
    }
}
