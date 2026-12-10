package me.ders.darknessutils.render;

import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class LockOverlayRenderer {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath("darknessutils", "lock_overlay.png");

    private LockOverlayRenderer() {}

    public static void draw(GuiGraphicsExtractor graphics, int x, int y) {
        try {
            if (SharedConstants.getCurrentVersion().id().startsWith("26.4")) {
                draw26_4(graphics, x, y);
            } else {
                draw26_3(graphics, x, y);
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not render the locked-slot overlay.", exception);
        }
    }

    private static void draw26_3(GuiGraphicsExtractor graphics, int x, int y)
            throws ReflectiveOperationException {
        Class<?> pipelineClass = Class.forName("net.minecraft.client.renderer.RenderPipelines");
        Field pipelineField = pipelineClass.getField("GUI_TEXTURED");
        Object pipeline = pipelineField.get(null);

        invokeBlit(graphics, pipeline, new Object[]{
                x, y, 0.0F, 0.0F, 16, 16, 256, 256, 256, 256
        });
    }

    private static void draw26_4(GuiGraphicsExtractor graphics, int x, int y)
            throws ReflectiveOperationException {
        Class<?> pipelineClass = Class.forName("net.minecraft.client.gui.GuiPipeline");
        Field pipelineField = pipelineClass.getField("TEXTURED");
        Object pipeline = pipelineField.get(null);

        invokeBlit(graphics, pipeline, new Object[]{
                x, y, 0, 0, 16, 16, 16, 16
        });
    }

    private static void invokeBlit(
            GuiGraphicsExtractor graphics, Object pipeline, Object[] coordinates
    ) throws ReflectiveOperationException {
        for (Method method : graphics.getClass().getMethods()) {
            Class<?>[] parameters = method.getParameterTypes();
            if (method.getName().equals("blit")
                    && parameters.length == coordinates.length + 2
                    && parameters[0].isInstance(pipeline)
                    && parameters[1].isInstance(TEXTURE)) {
                Object[] arguments = new Object[coordinates.length + 2];
                arguments[0] = pipeline;
                arguments[1] = TEXTURE;
                System.arraycopy(coordinates, 0, arguments, 2, coordinates.length);
                method.invoke(graphics, arguments);
                return;
            }
        }

        throw new NoSuchMethodException("No compatible GuiGraphicsExtractor.blit overload was found.");
    }
}
