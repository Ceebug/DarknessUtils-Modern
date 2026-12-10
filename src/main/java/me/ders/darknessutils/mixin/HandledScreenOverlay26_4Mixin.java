package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.components.inventory.SlotWidget")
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
        int lockedSlot = darknessutils$getPlayerSlotIndex(slot, client.player.getInventory());
        if (lockedSlot < 0 || !SlotLocking.isLocked(lockedSlot)) {
            return;
        }

        // SlotWidget is positioned in screen coordinates; Slot.x/y are container-relative.
        int x = darknessutils$getWidgetCoordinate("getX", slot.x);
        int y = darknessutils$getWidgetCoordinate("getY", slot.y);
        LockOverlayRenderer.draw(graphics, x, y);
    }

    private int darknessutils$getPlayerSlotIndex(Slot slot, Inventory inventory) {
        if (slot.container == inventory) {
            return slot.getContainerSlot();
        }

        // 26.4 stores equipment slots in PlayerEquipment rather than Inventory.
        if (slot.container.getClass().getSimpleName().equals("PlayerEquipment")) {
            int equipmentIndex = slot.getContainerSlot();
            if (equipmentIndex >= 0 && equipmentIndex <= 4) {
                return 36 + equipmentIndex;
            }
        }

        return -1;
    }

    private int darknessutils$getWidgetCoordinate(String methodName, int fallback) {
        try {
            return ((Number) getClass().getMethod(methodName).invoke(this)).intValue();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not read SlotWidget " + methodName + " coordinate.", exception);
        }
    }
}
