package guideme.internal.neoforge.platform;

import guideme.internal.platform.services.IClientPlatformHelper.FluidAppearance;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public final class NeoForgeFluids {
    private NeoForgeFluids() {
    }

    public static FluidAppearance getAppearance(FluidStack stack) {
        if (stack.isEmpty() && stack.getFluid() != Fluids.EMPTY) {
            stack = new FluidStack(stack.typeHolder(), 1, stack.getComponentsPatch());
        }

        var model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(stack.getFluid().defaultFluidState());
        var tintSource = model.fluidTintSource();
        return new FluidAppearance(model.stillMaterial().sprite(),
                tintSource != null ? tintSource.colorAsStack(stack) : -1);
    }
}
