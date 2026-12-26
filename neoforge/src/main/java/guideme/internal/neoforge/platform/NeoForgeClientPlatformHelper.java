package guideme.internal.neoforge.platform;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import guideme.internal.platform.services.IClientPlatformHelper;
import guideme.internal.platform.services.SceneBlockModel;
import guideme.scene.level.GuidebookLevel;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;

public class NeoForgeClientPlatformHelper implements IClientPlatformHelper {
    @Override
    public KeyMapping createGuiKeyMapping(String name, int keyCode, String category) {
        return new KeyMapping(name, KeyConflictContext.GUI, InputConstants.Type.KEYSYM, keyCode, category);
    }

    @Override
    public void addClientTickEndListener(Runnable listener) {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post evt) -> listener.run());
    }

    @Override
    public FluidAppearance getFluidAppearance(Fluid fluid) {
        return NeoForgeFluids.getAppearance(new FluidStack(fluid, 1));
    }

    @Override
    public List<TextureAtlasSprite> getFluidSprites(FluidState fluidState) {
        var props = IClientFluidTypeExtensions.of(fluidState);
        var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        return List.of(atlas.apply(props.getStillTexture()), atlas.apply(props.getFlowingTexture()));
    }

    @Override
    public SceneBlockModel getBlockModel(GuidebookLevel level, BlockPos pos, BlockState blockState, BakedModel model) {
        var be = level.getBlockEntity(pos);
        var modelData = model.getModelData(level, pos, blockState, be != null ? be.getModelData() : ModelData.EMPTY);
        return new NeoForgeSceneBlockModel(level, pos.immutable(), blockState, model, modelData);
    }

    @Override
    public void onEntityAdded(Entity entity) {
        entity.onAddedToLevel();
    }

    private record NeoForgeSceneBlockModel(GuidebookLevel level, BlockPos pos, BlockState blockState, BakedModel model,
            ModelData modelData) implements SceneBlockModel {
        @Override
        public Iterable<RenderType> getRenderTypes() {
            return model.getRenderTypes(blockState, level.random, modelData);
        }

        @Override
        public void render(RenderType renderType, PoseStack poseStack, VertexConsumer consumer) {
            Minecraft.getInstance().getBlockRenderer().renderBatched(blockState, pos, level, poseStack, consumer, true,
                    level.random, modelData, renderType);
        }
    }
}
