package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void darknessutils$toggleLockedSlot(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!DarknessUtils.CONFIG.doSlotLocking()
                || DarknessUtils.lockBinding == null
                || !DarknessUtils.lockBinding.matches(event)) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        Slot slot = darknessutils$getHoveredSlotCompat();
        if (slot == null) return;

        int lockedSlot = SlotLocking.getPlayerSlotIndex(slot, client.player.getInventory());
        if (lockedSlot >= 0) {
            SlotLocking.toggleSlot(lockedSlot);
            cir.setReturnValue(true);
        }
    }

    /**
     * Resolve the slot under the cursor across both supported screen implementations.
     * 26.3 exposes getHoveredSlot(mouseX, mouseY); newer slot-widget screens may
     * expose either that overload or a no-argument accessor.
     */
    private Slot darknessutils$getHoveredSlotCompat() {
        try {
            java.lang.reflect.Method getter;
            Object hovered;
            try {
                getter = AbstractContainerScreen.class.getDeclaredMethod(
                        "getHoveredSlot", double.class, double.class
                );
                getter.setAccessible(true);
                double mouseX = clientMouseX();
                double mouseY = clientMouseY();
                hovered = getter.invoke(this, mouseX, mouseY);
            } catch (NoSuchMethodException ignored) {
                getter = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
                getter.setAccessible(true);
                hovered = getter.invoke(this);
            }

            if (hovered instanceof Slot slot) {
                return slot;
            }
            if (hovered != null) {
                java.lang.reflect.Method slotGetter = hovered.getClass().getMethod("slot");
                Object slot = slotGetter.invoke(hovered);
                return slot instanceof Slot result ? result : null;
            }
            return null;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not retrieve the hovered inventory slot.", exception);
        }
    }

    private double clientMouseX() {
        Minecraft client = Minecraft.getInstance();
        return client.mouseHandler.getScaledXPos(client.getWindow());
    }

    private double clientMouseY() {
        Minecraft client = Minecraft.getInstance();
        return client.mouseHandler.getScaledYPos(client.getWindow());
    }
}
