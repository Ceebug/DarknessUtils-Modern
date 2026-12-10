package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Extracts locked-slot overlays after the complete 26.4 inventory screen has
 * extracted its slot groups and carried item. This keeps the overlay above
 * every slot render operation instead of inserting it into an individual
 * SlotWidget's render pass.
 *
 * All 26.4-only widget access is reflective so this mixin compiles against
 * the 26.3 game jar used to produce the universal JAR.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenOverlay26_4Mixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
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
        // 26.4 registers each SlotGroup as a screen child with addWidget().
        // The groups then expose their SlotWidgets through children().
        for (Object screenChild : ((Screen) (Object) this).children()) {
            List<?> slotWidgets = darknessutils$getChildren(screenChild);
            if (slotWidgets == null) {
                continue;
            }

            for (Object widget : slotWidgets) {
                Slot slot = darknessutils$getSlot(widget);
                if (slot == null || slot.container != inventory || !slot.isActive()) {
                    continue;
                }

                int inventoryIndex = SlotLocking.getPlayerSlotIndex(slot, inventory);
                if (inventoryIndex >= 0 && SlotLocking.isLocked(inventoryIndex)) {
                    int x = darknessutils$getCoordinate(widget, "getX");
                    int y = darknessutils$getCoordinate(widget, "getY");
                    // SlotWidget is positioned at itemX - 1, itemY - 1 (18x18
                    // widget with a one-pixel border); draw26_4 adds the inset.
                    LockOverlayRenderer.draw26_4(graphics, x, y);
                }
            }
        }
    }

    private static List<?> darknessutils$getChildren(Object container) {
        try {
            Method accessor = container.getClass().getMethod("children");
            Object value = accessor.invoke(container);
            return value instanceof List<?> children ? children : null;
        } catch (NoSuchMethodException exception) {
            return null;
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not read a 26.4 inventory SlotGroup.", exception);
        }
    }

    private static Slot darknessutils$getSlot(Object widget) {
        try {
            Method accessor = widget.getClass().getMethod("slot");
            Object value = accessor.invoke(widget);
            return value instanceof Slot slot ? slot : null;
        } catch (NoSuchMethodException exception) {
            return null;
        } catch (IllegalAccessException | InvocationTargetException exception) {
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
