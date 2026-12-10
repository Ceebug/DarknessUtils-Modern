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
public abstract class HandledScreenKeybind26_4Mixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void darknessutils$toggleLockedSlot(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!DarknessUtils.CONFIG.doSlotLocking()
                || DarknessUtils.lockBinding == null
                || !DarknessUtils.lockBinding.matches(event)) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        Slot slot = darknessutils$getHoveredSlot();
        if (slot == null) return;

        int playerSlot = SlotLocking.getPlayerSlotIndex(slot, client.player.getInventory());
        if (playerSlot >= 0) {
            SlotLocking.toggleSlot(playerSlot);
            cir.setReturnValue(true);
        }
    }

    /**
     * Minecraft 26.4's container screen exposes the hovered widget rather
     * than the 26.3 hoveredSlot field. Keep this lookup isolated to 26.4.
     */
    private Slot darknessutils$getHoveredSlot() {
        try {
            Method getter = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
            getter.setAccessible(true);
            Object hovered = getter.invoke(this);
            if (hovered instanceof Slot slot) {
                return slot;
            }
            if (hovered == null) {
                return null;
            }

            Method slotGetter = hovered.getClass().getMethod("slot");
            Object slot = slotGetter.invoke(hovered);
            return slot instanceof Slot result ? result : null;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not retrieve the hovered 26.4 inventory slot.", exception);
        }
    }
}
