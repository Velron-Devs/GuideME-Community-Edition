package guideme.internal.fabric.item;

import guideme.internal.item.GuideItem;
import guideme.internal.item.GuideItemOverrides;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

class GuideItemUnbakedModel implements UnbakedModel {
    @Override
    public Collection<ResourceLocation> getDependencies() {
        return List.of(GuideItem.BASE_MODEL_ID);
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
        resolver.apply(GuideItem.BASE_MODEL_ID).resolveParents(resolver);
    }

    @Override
    public BakedModel bake(ModelBaker modelBaker, Function<Material, TextureAtlasSprite> sprites,
            ModelState modelState) {
        var baseModel = modelBaker.bake(GuideItem.BASE_MODEL_ID, modelState);
        return new GuideItemModel(baseModel, new GuideItemOverrides(baseModel, modelBaker, modelState));
    }

    private static class GuideItemModel extends ForwardingBakedModel {
        private final ItemOverrides overrides;

        GuideItemModel(BakedModel baseModel, ItemOverrides overrides) {
            this.wrapped = baseModel;
            this.overrides = overrides;
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }
    }
}
