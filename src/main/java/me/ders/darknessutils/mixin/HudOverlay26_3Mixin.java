package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudOverlay26_3Mixin {
    @Inject(
            method = "extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At("TAIL")
    )
    private void darknessutils$drawLockedHotbarOverlays(
            GuiGraphicsExtractor graphics,
            DeltaTracker deltaTracker,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !DarknessUtils.CONFIG.doSlotLocking()) {
            return;
        }

        // Draw after vanilla has finished the hotbar so empty slots are covered too.
        int firstSlotX = graphics.guiWidth() / 2 - 90 + 2;
        int slotY = graphics.guiHeight() - 16 - 3;
        for (int slot = 0; slot < 9; slot++) {
            if (SlotLocking.isLocked(slot)) {
                LockOverlayRenderer.draw(graphics, firstSlotX + slot * 20, slotY);
            }
        }
    }
}
