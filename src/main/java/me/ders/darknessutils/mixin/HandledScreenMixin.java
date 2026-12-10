package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import net.minecraft.SharedConstants;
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
                || !DarknessUtils.lockBinding.matches(event)) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        Slot slot = darknessutils$getHoveredSlotCompat();
        if (slot != null && slot.container == client.player.getInventory()) {
            SlotLocking.toggleSlot(slot.getContainerSlot());
            cir.setReturnValue(true);
        }
    }

    /**
     * 26.3 returns a Slot directly; 26.4 wraps the hovered slot in SlotWidget.
     */
    private Slot darknessutils$getHoveredSlotCompat() {
        try {
            Method getter = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
            getter.setAccessible(true);
            Object hovered = getter.invoke(this);
            if (hovered == null) return null;
            if (SharedConstants.getCurrentVersion().id().startsWith("26.4")) {
                return (Slot) hovered.getClass().getMethod("slot").invoke(hovered);
            }
            return (Slot) hovered;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not retrieve the hovered inventory slot.", exception);
        }
    }
}