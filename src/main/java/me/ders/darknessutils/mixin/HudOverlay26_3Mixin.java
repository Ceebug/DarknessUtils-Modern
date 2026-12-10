package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudOverlay26_3Mixin {
    @Inject(
            method = "extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("TAIL")
    )
    private void darknessutils$drawLockedHotbarOverlay(
            GuiGraphicsExtractor graphics,
            int x,
            int y,
            DeltaTracker deltaTracker,
            Player player,
            ItemStack itemStack,
            int seed,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || player != client.player || !DarknessUtils.CONFIG.doSlotLocking()) {
            return;
        }

        // Vanilla supplies the actual item coordinates for each hotbar slot.
        int firstSlotX = graphics.guiWidth() / 2 - 90 + 2;
        int relativeX = x - firstSlotX;
        int slot = Math.round(relativeX / 20.0F);
        if (slot < 0 || slot >= 9 || Math.abs(relativeX - slot * 20) > 3) {
            return;
        }

        if (SlotLocking.isLocked(slot)) {
            LockOverlayRenderer.draw(graphics, x, y);
        }
    }
}
