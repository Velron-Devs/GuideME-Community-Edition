package guideme.internal.fabric;

import guideme.internal.GuideME;
import guideme.internal.GuideReloadListener;
import guideme.scene.GuidebookLevelRenderer;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

class FabricGuideReloadListener extends GuideReloadListener implements IdentifiableResourceReloadListener {
    @Override
    public ResourceLocation getFabricId() {
        return GuideME.makeId("guides");
    }

    @Override
    protected void apply(Result result, ResourceManager resourceManager, ProfilerFiller profiler) {
        // The block models that they were made from were replaced
        GuidebookLevelRenderer.freeMeshCaches();
        super.apply(result, resourceManager, profiler);
    }
}
