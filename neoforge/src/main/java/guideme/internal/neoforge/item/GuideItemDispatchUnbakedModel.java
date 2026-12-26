package guideme.internal.neoforge.item;

import guideme.internal.item.GuideItem;
import guideme.internal.item.GuideItemOverrides;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;

public class GuideItemDispatchUnbakedModel implements IUnbakedGeometry<GuideItemDispatchUnbakedModel> {
    @Override
    public BakedModel bake(IGeometryBakingContext geometryBakingContext,
            ModelBaker modelBaker,
            Function<Material, TextureAtlasSprite> sprites,
            ModelState modelState,
            ItemOverrides itemOverrides) {
        var baseModel = modelBaker.bake(GuideItem.BASE_MODEL_ID, modelState, sprites);
        return new GuideItemDispatchModel(baseModel,
                new GuideItemOverrides(baseModel, modelBaker, modelState));
    }
}
