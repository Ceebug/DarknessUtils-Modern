package me.ders.darknessutils.render;

import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class LockOverlayRenderer {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("darknessutils", "textures/gui/lock_overlay.png");

    private LockOverlayRenderer() {}

    /**
     * Draws an inventory-screen slot overlay. SlotWidget coordinates need the one-pixel inset.
     */
    public static void draw(GuiGraphicsExtractor graphics, int x, int y) {
        drawAt(graphics, x + 1, y + 1);
    }

    /**
     * Draws the full 256x256 overlay texture in a 16x16 inventory slot on 26.4.
     * The 10-argument blit overload samples only a 16x16 source region; 26.4's
     * 12-argument overload is required to scale the complete texture down.
     */
    public static void draw26_4(GuiGraphicsExtractor graphics, int x, int y) {
        drawAt26_4(graphics, x + 1, y + 1);
    }

    private static void drawAt26_4(GuiGraphicsExtractor graphics, int x, int y) {
        try {
            Class<?> pipelineClass = Class.forName("net.minecraft.client.gui.GuiPipeline");
            Object pipeline = pipelineClass.getField("TEXTURED").get(null);

            for (Method method : graphics.getClass().getMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (method.getName().equals("blit")
                        && parameters.length == 12
                        && parameters[0].isInstance(pipeline)
                        && parameters[1].isInstance(TEXTURE)
                        && parameters[2] == int.class
                        && parameters[3] == int.class
                        && parameters[4] == float.class
                        && parameters[5] == float.class
                        && parameters[6] == int.class
                        && parameters[7] == int.class
                        && parameters[8] == int.class
                        && parameters[9] == int.class
                        && parameters[10] == int.class
                        && parameters[11] == int.class) {
                    method.invoke(graphics, pipeline, TEXTURE, x, y, 0.0F, 0.0F,
                            16, 16, 256, 256, 256, 256);
                    return;
                }
            }

            throw new NoSuchMethodException("Could not find the 12-argument 26.4 textured GUI blit overload.");
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not render the 26.4 locked-slot overlay.", exception);
        }
    }

    /**
     * Draws a HUD hotbar overlay. HUD slot coordinates already point at the 16x16 item area,
     * so they must not receive the inventory-screen inset.
     */
    public static void drawHotbar(GuiGraphicsExtractor graphics, int x, int y) {
        drawAt(graphics, x, y);
    }

    private static void drawAt(GuiGraphicsExtractor graphics, int x, int y) {
        try {
            String version = SharedConstants.getCurrentVersion().id();
            Class<?> pipelineClass = Class.forName(
                    version.startsWith("26.4")
                            ? "net.minecraft.client.gui.GuiPipeline"
                            : "net.minecraft.client.renderer.RenderPipelines"
            );
            Field pipelineField = pipelineClass.getField(
                    version.startsWith("26.4") ? "TEXTURED" : "GUI_TEXTURED"
            );
            Object pipeline = pipelineField.get(null);

            invokeBlit(graphics, pipeline, x, y);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not render the locked-slot overlay.", exception);
        }
    }

    private static void invokeBlit(GuiGraphicsExtractor graphics, Object pipeline, int x, int y)
            throws ReflectiveOperationException {
        for (Method method : graphics.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getName().equals("blit")
                    && parameters.length == 10
                    && parameters[0].isInstance(pipeline)
                    && parameters[1].isInstance(TEXTURE)
                    && parameters[2] == int.class
                    && parameters[3] == int.class
                    && parameters[4] == float.class
                    && parameters[5] == float.class
                    && parameters[6] == int.class
                    && parameters[7] == int.class
                    && parameters[8] == int.class
                    && parameters[9] == int.class) {
                method.invoke(graphics, pipeline, TEXTURE, x, y, 0.0F, 0.0F, 16, 16, 256, 256);
                return;
            }
        }

        throw new NoSuchMethodException("Could not find the textured GUI blit overload.");
    }
}
