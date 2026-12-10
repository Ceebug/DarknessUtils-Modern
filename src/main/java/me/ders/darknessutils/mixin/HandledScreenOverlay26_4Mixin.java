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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Draws locked-slot overlays after every SlotWidget in a 26.4 SlotGroup has
 * finished extracting its render state. The SlotWidget type is resolved
 * reflectively so this class can still compile against the 26.3 game jar.
 */
@Mixin(targets = "net.minecraft.client.gui.components.inventory.SlotGroup")
public abstract class HandledScreenOverlay26_4Mixin {
    @Shadow
    public abstract List<?> children();

    @Inject(
            method = "extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At("TAIL"),
            require = 1
    )
    private void darknessutils$drawLockedSlotOverlays(
            GuiGraphicsExtractor graphics,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !DarknessUtils.CONFIG.doSlotLocking()) {
            return;
        }

        Inventory inventory = client.player.getInventory();
        for (Object child : children()) {
            Slot slot = darknessutils$getSlot(child);
            if (slot == null || slot.container != inventory || !slot.isActive()) {
                continue;
            }

            int inventoryIndex = SlotLocking.getPlayerSlotIndex(slot, inventory);
            if (inventoryIndex >= 0 && SlotLocking.isLocked(inventoryIndex)) {
                int x = darknessutils$getCoordinate(child, "getX");
                int y = darknessutils$getCoordinate(child, "getY");
                // SlotWidget is positioned at itemX - 1, itemY - 1 (18x18
                // widget with a one-pixel border), so draw26_4's +1 inset
                // lands exactly on the 16x16 item rectangle.
                LockOverlayRenderer.draw26_4(graphics, x, y);
            }
        }
    }

    private static Slot darknessutils$getSlot(Object widget) {
        try {
            Method accessor = widget.getClass().getMethod("slot");
            Object value = accessor.invoke(widget);
            return value instanceof Slot slot ? slot : null;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not read a 26.4 inventory SlotWidget slot.", exception);
        }
    }

    private static int darknessutils$getCoordinate(Object widget, String methodName) {
        try {
            Object value = widget.getClass().getMethod(methodName).invoke(widget);
            if (value instanceof Integer coordinate) {
                return coordinate;
            }
            throw new IllegalStateException("SlotWidget " + methodName + "() did not return an int.");
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not read a 26.4 inventory SlotWidget coordinate.", exception);
        }
    }
}
