package guideme.internal.neoforge.platform;

import guideme.internal.platform.services.IClientPlatformHelper.FluidAppearance;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

public final class NeoForgeFluids {
    private NeoForgeFluids() {
    }

    public static FluidAppearance getAppearance(FluidStack stack) {
        if (stack.isEmpty() && stack.getFluid() != Fluids.EMPTY) {
            stack = new FluidStack(stack.getFluidHolder(), 1, stack.getComponentsPatch());
        }

        var attributes = IClientFluidTypeExtensions.of(stack.getFluid());
        var sprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(attributes.getStillTexture(stack));
        return new FluidAppearance(sprite, attributes.getTintColor(stack));
    }
}
