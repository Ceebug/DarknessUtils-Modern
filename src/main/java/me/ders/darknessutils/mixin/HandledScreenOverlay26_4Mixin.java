package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class HandledScreenOverlay26_4Mixin {
    @Shadow
    public abstract Slot slot();

    @Inject(
            method = "extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At("TAIL"),
            require = 1
    )
    private void darknessutils$drawLockedSlotOverlay(
            GuiGraphicsExtractor graphics,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !DarknessUtils.CONFIG.doSlotLocking()) {
            return;
        }

        Slot slot = slot();
        Inventory inventory = client.player.getInventory();

        // In 26.4 InventoryMenu's four ArmorSlots use this same Inventory
        // container and its equipment indices 39, 38, 37 and 36.
        if (slot.container != inventory) {
            return;
        }

        int inventoryIndex = slot.getContainerSlot();
        if (inventoryIndex < 36 || inventoryIndex > 40
                || !SlotLocking.isLocked(inventoryIndex)) {
            return;
        }

        // SlotWidget is positioned at (slot.x + leftPos - 1,
        // slot.y + topPos - 1); draw() applies the one-pixel inset.
        AbstractWidget widget = (AbstractWidget) (Object) this;
        LockOverlayRenderer.draw26_4(graphics, widget.getX(), widget.getY());
    }
}
