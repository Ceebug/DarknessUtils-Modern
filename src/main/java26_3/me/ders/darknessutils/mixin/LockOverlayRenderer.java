package me.ders.darknessutils.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

final class LockOverlayRenderer {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("darknessutils", "lock_overlay.png");

    private LockOverlayRenderer() {}

    static void draw(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE,
                x, y, 0.0F, 0.0F, 16, 16, 256, 256, 256, 256);
    }
}
