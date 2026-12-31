package guideme.internal.fabric.mixin;

import guideme.render.GuiAssets;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public class TextureAtlasMixin {
    @Shadow
    @Final
    private Identifier location;

    @Inject(method = "upload", at = @At("TAIL"))
    private void guideme$resetSprites(SpriteLoader.Preparations preparations, CallbackInfo ci) {
        if (location.equals(AtlasIds.GUI)) {
            GuiAssets.resetSprites();
        }
    }
}
