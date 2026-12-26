package guideme.render;

import guideme.internal.neoforge.platform.NeoForgeFluids;
import guideme.internal.util.FluidBlitter;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The methods of {@link RenderContext} that only exist on NeoForge.
 */
public interface LoaderRenderContext {
    GuiGraphics guiGraphics();

    default void renderFluid(FluidStack stack, int x, int y, int z, int width, int height) {
        FluidBlitter.create(NeoForgeFluids.getAppearance(stack))
                .dest(x, y, width, height)
                .blit(guiGraphics());
    }
}
