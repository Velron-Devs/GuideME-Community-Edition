package guideme.internal.fabric.platform;

import guideme.internal.platform.services.IClientPlatformHelper.FluidAppearance;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.Minecraft;

public final class FabricFluids {
    private FabricFluids() {
    }

    public static FluidAppearance getAppearance(FluidVariant variant) {
        // Minecraft has a model with the missing texture for fluids that nothing says how to draw
        var model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(variant.getFluid().defaultFluidState());
        return new FluidAppearance(model.stillMaterial().sprite(), FluidVariantRendering.getColor(variant));
    }
}
