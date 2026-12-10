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

        // SlotWidget coordinates are absolute screen coordinates.
        int x = darknessutils$getWidgetCoordinate("getX");
        int y = darknessutils$getWidgetCoordinate("getY");
        LockOverlayRenderer.draw(graphics, x, y);
    }

    private int darknessutils$getPlayerSlotIndex(Slot slot, Inventory inventory) {
        if (slot.container == inventory) {
            return slot.getContainerSlot();
        }

        if (slot.container.getClass().getName().equals("net.minecraft.world.entity.player.PlayerEquipment")) {
            // EquipmentSlot#getIndex is the entity-slot index, not enum ordinal:
            // feet=1, legs=2, chest=3, head=4, offhand=5.
            return switch (slot.getContainerSlot()) {
                case 1 -> 36;
                case 2 -> 37;
                case 3 -> 38;
                case 4 -> 39;
                case 5 -> 40;
                default -> -1;
            };
        }

        return -1;
    }

    private int darknessutils$getWidgetCoordinate(String methodName) {
        try {
            return ((Number) getClass().getMethod(methodName).invoke(this)).intValue();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not read SlotWidget " + methodName + " coordinate.", exception);
        }
    }
}
