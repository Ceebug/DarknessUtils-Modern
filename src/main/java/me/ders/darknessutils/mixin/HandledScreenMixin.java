package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Method;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {

    @Shadow @Final protected AbstractContainerMenu menu;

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
        if (slot != null && slot.container == client.player.getInventory()) {
            SlotLocking.toggleSlot(slot.getContainerSlot());
            cir.setReturnValue(true);
        }
    }

    /**
     * 26.3 returns a Slot directly; 26.4 wraps the hovered slot in SlotWidget.
     * Reflection keeps both paths in this one shared source set.
     */
    private Slot darknessutils$getHoveredSlotCompat() {
        try {
            Method getter = AbstractContainerScreen.class.getDeclaredMethod("getHoveredSlot");
            getter.setAccessible(true);
            Object hovered = getter.invoke(this);
            if (hovered == null) return null;

            if (SharedConstants.getCurrentVersion().id().startsWith("26.4")) {
                Method slotGetter = hovered.getClass().getMethod("slot");
                return (Slot) slotGetter.invoke(hovered);
            }

            return (Slot) hovered;
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not retrieve the hovered inventory slot.", exception);
        }
    }

    // 26.3 passes mouse coordinates to extractSlots.
    @Inject(
            method = "extractSlots(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V",
            at = @At("TAIL"),
            require = 0
    )
    private void darknessutils$drawLockedSlotOverlays26_3(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci
    ) {
        if (!SharedConstants.getCurrentVersion().id().startsWith("26.4")) {
            darknessutils$drawLockedSlotOverlays(graphics);
        }
    }

    // 26.4 removed the mouse-coordinate parameters from extractSlots.
    @Inject(
            method = "extractSlots(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At("TAIL"),
            require = 0
    )
    private void darknessutils$drawLockedSlotOverlays26_4(
            GuiGraphicsExtractor graphics, CallbackInfo ci
    ) {
        if (SharedConstants.getCurrentVersion().id().startsWith("26.4")) {
            darknessutils$drawLockedSlotOverlays(graphics);
        }
    }

    private void darknessutils$drawLockedSlotOverlays(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !DarknessUtils.CONFIG.doSlotLocking()) return;

        Inventory inventory = client.player.getInventory();
        for (Slot slot : menu.slots) {
            if (slot.container == inventory && SlotLocking.isLocked(slot.getContainerSlot())) {
                LockOverlayRenderer.draw(graphics, slot.x, slot.y);
            }
        }
    }
}
