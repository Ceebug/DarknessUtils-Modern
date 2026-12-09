package me.ders.darknessutils.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.TabButton;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.components.tabs.MenuTabBar$MenuTabButton")
public abstract class YaclTabButtonMixin {
    @Inject(method = "extractWidgetRenderState", at = @At("TAIL"))
    private void darknessutils$drawConfigTabIcon(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                  float partialTick, CallbackInfo ci) {
        TabButton button = (TabButton) (Object) this;
        Component title = button.tab().getTabTitle();
        String name = title.getString();
        String texture = switch (name) {
            case "     Slot locking" -> "LocksTabIcon.png";
            case "     Warnings" -> "WarningsTabIcon.png";
            case "     Highlighting" -> "HighlightingTabIcon.png";
            default -> null;
        };
        if (texture == null) return;

        graphics.blit(RenderPipelines.GUI_TEXTURED,
                Identifier.fromNamespaceAndPath("darknessutils", texture),
                button.getX() + 4, button.getY() + 4,
                0.0F, 0.0F, 16, 16, 16, 16);
    }
}
