package me.ders.darknessutils.mixin;

import me.ders.darknessutils.DarknessUtils;
import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;
import java.util.List;

@Mixin(targets = "net.minecraft.client.gui.components.inventory.SlotGroup")
public abstract class HandledScreenOverlay26_4Mixin {
    @Shadow
    public abstract List<?> children();

    private static Method darknessutils$slotAccessor;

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
            if (!(child instanceof AbstractWidget widget)) {
                continue;
            }

            Slot slot = darknessutils$getSlot(child);
            if (!slot.isActive()) {
                continue;
            }

            int inventoryIndex = SlotLocking.getPlayerSlotIndex(slot, inventory);
            if (inventoryIndex >= 0 && SlotLocking.isLocked(inventoryIndex)) {
                // SlotWidget's bounds include a one-pixel border; draw26_4
                // offsets to the exact 16x16 item area.
                LockOverlayRenderer.draw26_4(graphics, widget.getX(), widget.getY());
            }
        }
    }

    private static Slot darknessutils$getSlot(Object widget) {
        try {
            Method accessor = darknessutils$slotAccessor;
            if (accessor == null) {
                accessor = widget.getClass().getMethod("slot");
                darknessutils$slotAccessor = accessor;
            }
            return (Slot) accessor.invoke(widget);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not read a 26.4 SlotWidget's slot.", exception);
        }
    }
}
