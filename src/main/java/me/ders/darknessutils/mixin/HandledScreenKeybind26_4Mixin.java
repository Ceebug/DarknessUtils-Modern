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

import java.lang.reflect.InvocationTargetException;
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
     * 26.4 introduced SlotWidget, which is absent from the 26.3 compile
     * classpath. Resolve the 26.4-only widget through reflection so this
     * version-gated mixin remains compilable against both supported versions.
     */
    private Slot darknessutils$getHoveredSlot() {
        try {
            Method getHoveredSlot = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
            getHoveredSlot.setAccessible(true);
            Object hoveredWidget = getHoveredSlot.invoke(this);
            if (hoveredWidget == null) return null;

            Method getSlot = hoveredWidget.getClass().getMethod("slot");
            return (Slot) getSlot.invoke(hoveredWidget);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not read the hovered 26.4 inventory slot.", exception);
        }
    }
}
