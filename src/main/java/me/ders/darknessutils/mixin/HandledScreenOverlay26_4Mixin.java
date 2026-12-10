package me.ders.darknessutils.mixin;

import me.ders.darknessutils.features.SlotLocking;
import me.ders.darknessutils.render.LockOverlayRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public abstract class HandledScreenOverlay26_4Mixin {
    @Shadow
    public abstract Slot slot();

    @Inject(
            method = "extractWidgetRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V",
            at = @At("TAIL"),
            require = 1
    )
    private void darknessutils$drawLockedSlotOverlay(
            GuiGraphicsExtractor graphics,
            CallbackInfo ci
    ) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        Inventory inventory = client.player.getInventory();
        Slot slot = slot();
        if (slot.container == inventory && SlotLocking.isLocked(slot.getContainerSlot())) {
            // SlotWidget coordinates include a one-pixel border. The renderer
            // offsets into the exact 16x16 item area.
            LockOverlayRenderer.draw26_4(graphics, ((SlotWidget) (Object) this).getX(),
                    ((SlotWidget) (Object) this).getY());
        }
    }
}
