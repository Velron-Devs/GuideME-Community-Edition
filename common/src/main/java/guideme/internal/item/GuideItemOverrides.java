package guideme.internal.item;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import guideme.internal.GuideRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Makes the generic guide item look like the model that its guide asks for.
 */
public class GuideItemOverrides extends ItemOverrides {
    private final BakedModel baseModel;
    private final LoadingCache<ResourceLocation, BakedModel> modelCache;

    /**
     * @param baseModel Used for guides that don't ask for a model.
     */
    public GuideItemOverrides(BakedModel baseModel, ModelBaker modelBaker, ModelState modelState) {
        this.baseModel = baseModel;
        this.modelCache = CacheBuilder.newBuilder().build(new CacheLoader<>() {
            @Override
            public BakedModel load(ResourceLocation modelId) {
                var model = modelBaker.getModel(modelId);
                model.resolveParents(modelBaker::getModel);
                // Through the baker: only it makes the quads of models based on item/generated
                return modelBaker.bake(modelId, modelState);
            }
        });
    }

    @Override
    public @Nullable BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
            @Nullable LivingEntity entity, int seed) {
        var guideId = GuideItem.getGuideId(stack);
        if (guideId != null) {
            var guide = GuideRegistry.getById(guideId);
            if (guide != null && guide.getItemSettings().itemModel().isPresent()) {
                return modelCache.getUnchecked(guide.getItemSettings().itemModel().get());
            }
        }

        return baseModel;
    }
}
