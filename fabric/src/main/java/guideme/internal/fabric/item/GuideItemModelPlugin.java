package guideme.internal.fabric.item;

import guideme.internal.item.GuideItem;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.resources.ResourceLocation;

/**
 * Takes over the generic guide item's model. Its JSON file only names NeoForge's model loader, which means nothing to
 * Fabric.
 */
public class GuideItemModelPlugin implements ModelLoadingPlugin {
    private static final ResourceLocation MODEL_ID = GuideItem.ID.withPrefix("item/");

    @Override
    public void onInitializeModelLoader(Context pluginContext) {
        pluginContext.resolveModel()
                .register(context -> context.id().equals(MODEL_ID) ? new GuideItemUnbakedModel() : null);
    }
}
