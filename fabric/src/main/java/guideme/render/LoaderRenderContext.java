package guideme.render;

import guideme.internal.fabric.platform.FabricFluids;
import guideme.internal.util.FluidBlitter;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The methods of {@link RenderContext} that only exist on Fabric.
 */
public interface LoaderRenderContext {
    GuiGraphicsExtractor guiGraphics();

    default void renderFluid(FluidVariant variant, int x, int y, int width, int height) {
        FluidBlitter.create(FabricFluids.getAppearance(variant))
                .dest(x, y, width, height)
                .blit(guiGraphics());
    }
}
