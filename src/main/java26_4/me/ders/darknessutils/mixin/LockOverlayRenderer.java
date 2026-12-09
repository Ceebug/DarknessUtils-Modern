package me.ders.darknessutils.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.GuiPipeline;
import net.minecraft.resources.Identifier;

final class LockOverlayRenderer {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("darknessutils", "lock_overlay.png");

    private LockOverlayRenderer() {}

    static void draw(GuiGraphicsExtractor graphics, int x, int y) {
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE,
                x, y, 0, 0, 16, 16, 16, 16);
    }
}
