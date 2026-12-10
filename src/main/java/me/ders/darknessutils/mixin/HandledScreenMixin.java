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
     * 26.3 returns Slot; 26.4 returns SlotWidget. Both versions expose the
     * no-argument getHoveredSlot accessor.
     */
    private Slot darknessutils$getHoveredSlotCompat() {
        try {
            boolean is26_4 = net.minecraft.SharedConstants.getCurrentVersion().id().startsWith("26.4");
            Method getter = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
            getter.setAccessible(true);
            Object hovered = getter.invoke(this);

            if (is26_4 && hovered != null) {
                hovered = hovered.getClass().getMethod("slot").invoke(hovered);
            }

            return hovered instanceof Slot slot ? slot : null;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not retrieve the hovered inventory slot.", exception);
        }
    }
}
