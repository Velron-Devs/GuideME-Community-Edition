package guideme.render;

import guideme.internal.fabric.platform.FabricFluids;
import guideme.internal.util.FluidBlitter;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The methods of {@link RenderContext} that only exist on Fabric.
 */
public interface LoaderRenderContext {
    GuiGraphics guiGraphics();

    default void renderFluid(FluidVariant variant, int x, int y, int z, int width, int height) {
        FluidBlitter.create(FabricFluids.getAppearance(variant))
                .dest(x, y, width, height)
                .zOffset(z)
                .blit(guiGraphics());
    }
}
