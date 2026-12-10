package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.entity.player.Inventory;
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
        if (slot != null) {
            int lockedSlot = darknessutils$getPlayerSlotIndex(slot, client.player.getInventory());
            if (lockedSlot >= 0) {
                SlotLocking.toggleSlot(lockedSlot);
                cir.setReturnValue(true);
            }
        }
    }

    private int darknessutils$getPlayerSlotIndex(Slot slot, Inventory inventory) {
        if (slot.container == inventory) {
            return slot.getContainerSlot();
        }

        if (SharedConstants.getCurrentVersion().id().startsWith("26.4")
                && slot.container.getClass().getName().equals("net.minecraft.world.entity.player.PlayerEquipment")) {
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

    /**
     * 26.3 returns a Slot directly; 26.4 wraps the hovered slot in SlotWidget.
     */
    private Slot darknessutils$getHoveredSlotCompat() {
        try {
            boolean is26_4 = SharedConstants.getCurrentVersion().id().startsWith("26.4");
            Method getter;

            if (is26_4) {
                // 26.4 replaced the no-argument hovered-slot accessor with
                // getHoveredSlot(double mouseX, double mouseY).
                getter = AbstractContainerScreen.class.getDeclaredMethod(
                        "getHoveredSlot",
                        double.class,
                        double.class
                );
                getter.setAccessible(true);
                Minecraft client = Minecraft.getInstance();
                Object hovered = getter.invoke(
                        this,
                        client.mouseHandler.getScaledXPos(client.getWindow()),
                        client.mouseHandler.getScaledYPos(client.getWindow())
                );
                if (hovered == null) return null;
                return (Slot) hovered.getClass().getMethod("slot").invoke(hovered);
            }

            getter = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
            getter.setAccessible(true);
            return (Slot) getter.invoke(this);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not retrieve the hovered inventory slot.", exception);
        }
    }
}
