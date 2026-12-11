package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.components.inventory.SlotWidget")
public abstract class HandledScreenOverlay26_4Mixin {
    private static final Identifier DARKNESSUTILS$SLOT_HIGHLIGHT_FRONT =
            Identifier.withDefaultNamespace("container/slot_highlight_front");

    @Shadow
    @Final
    private Slot slot;

    @Inject(
            method = "extractSlotHighlight(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/resources/Identifier;)V",
            at = @At("HEAD"),
            require = 1
    )
    private void darknessutils$drawLockedSlotOverlay(
            GuiGraphicsExtractor graphics,
            Identifier highlightSprite,
            CallbackInfo ci
    ) {
        // Draw immediately before the foreground highlight, after the slot contents.
        if (!DARKNESSUTILS$SLOT_HIGHLIGHT_FRONT.equals(highlightSprite)) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !DarknessUtils.CONFIG.doSlotLocking()) {
            return;
        }

        Slot slot = this.slot;
        Inventory inventory = client.player.getInventory();
        if (slot.container == inventory
                && slot.isActive()
                && SlotLocking.isLocked(slot.getContainerSlot())) {
            // SlotWidget's origin is one pixel up/left of the 16x16 item area.
            // draw26_4 applies that one-pixel inset.
            AbstractWidget widget = (AbstractWidget) (Object) this;
            LockOverlayRenderer.draw26_4(graphics, widget.getX(), widget.getY());
        }
    }
}
