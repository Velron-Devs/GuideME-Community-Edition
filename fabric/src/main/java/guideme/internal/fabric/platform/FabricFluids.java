package guideme.internal.fabric.platform;

import guideme.internal.platform.services.IClientPlatformHelper.FluidAppearance;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;

public final class FabricFluids {
    private FabricFluids() {
    }

    public static FluidAppearance getAppearance(FluidVariant variant) {
        var sprite = FluidVariantRendering.getSprite(variant);
        if (sprite == null) {
            // Nothing says how to draw this fluid
            sprite = Minecraft.getInstance()
                    .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(MissingTextureAtlasSprite.getLocation());
        }
        return new FluidAppearance(sprite, FluidVariantRendering.getColor(variant));
    }
}
