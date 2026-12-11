package me.ders.darknessutils.mixin;

import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

/**
 * Shared container-screen mixin marker.
 *
 * Version-specific input handling and overlay rendering live in separate
 * mixins so the 26.3 implementation cannot be changed by 26.4 API work.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {
}
