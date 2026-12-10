package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudOverlay26_4Mixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At("TAIL"),
            require = 1
    )
    private void darknessutils$drawLockedHotbarOverlays(
            GuiGraphicsExtractor graphics,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !DarknessUtils.CONFIG.doSlotLocking()) {
            return;
        }

        // The 26.4 Renderable extraction API receives the graphics extractor only.
        // Slot item origins are width / 2 - 88, height - 19.
        int firstSlotX = graphics.guiWidth() / 2 - 88;
        int slotY = graphics.guiHeight() - 19;
        for (int slot = 0; slot < 9; slot++) {
            if (SlotLocking.isLocked(slot)) {
                LockOverlayRenderer.draw(graphics, firstSlotX + slot * 20, slotY);
            }
        }
    }
}
