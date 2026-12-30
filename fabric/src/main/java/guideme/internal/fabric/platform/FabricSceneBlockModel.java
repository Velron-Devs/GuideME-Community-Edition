package guideme.internal.fabric.platform;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import guideme.internal.platform.services.SceneBlockModel;
import guideme.internal.platform.services.SpriteRecorder;
import guideme.scene.level.GuidebookLevel;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.model.SpriteFinder;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Minecraft draws a whole block in one render type. Models made with Fabric's renderer API can choose another for each
 * quad, but outside of a chunk they are drawn into a single buffer as well. They are drawn here once per render type,
 * each time with only the quads that belong to it.
 */
record FabricSceneBlockModel(GuidebookLevel level, BlockPos pos, BlockState blockState,
        BakedModel model) implements SceneBlockModel {

    @Override
    public Iterable<RenderType> getRenderTypes() {
        var blockRenderType = ItemBlockRenderTypes.getChunkRenderType(blockState);
        if (model.isVanillaAdapter()) {
            return List.of(blockRenderType);
        }

        // Which ones it really uses is only known after drawing it
        var renderTypes = new LinkedHashSet<RenderType>();
        renderTypes.add(blockRenderType);
        for (var blendMode : BlendMode.values()) {
            if (blendMode.blockRenderLayer != null) {
                renderTypes.add(blendMode.blockRenderLayer);
            }
        }
        return renderTypes;
    }

    @Override
    public void render(RenderType renderType, PoseStack poseStack, VertexConsumer consumer) {
        var blockRenderer = Minecraft.getInstance().getBlockRenderer();
        if (model.isVanillaAdapter()) {
            blockRenderer.renderBatched(blockState, pos, level, poseStack, consumer, true, level.random);
        } else if (blockState.getRenderShape() == RenderShape.MODEL) {
            var quadsInRenderType = new SingleRenderTypeModel(model, renderType,
                    consumer instanceof SpriteRecorder recorder ? recorder : null);
            blockRenderer.getModelRenderer().tesselateBlock(level, quadsInRenderType, blockState, pos, poseStack,
                    consumer, true, level.random, blockState.getSeed(pos), OverlayTexture.NO_OVERLAY);
        }
    }

    private static class SingleRenderTypeModel extends ForwardingBakedModel {
        private final RenderType renderType;
        @Nullable
        private final SpriteRecorder spriteRecorder;

        SingleRenderTypeModel(BakedModel model, RenderType renderType, @Nullable SpriteRecorder spriteRecorder) {
            // The constructor that takes it is not in the oldest Fabric API we accept
            this.wrapped = model;
            this.renderType = renderType;
            this.spriteRecorder = spriteRecorder;
        }

        @Override
        public void emitBlockQuads(BlockAndTintGetter level, BlockState state, BlockPos pos,
                Supplier<RandomSource> randomSupplier, RenderContext context) {
            var blockRenderType = ItemBlockRenderTypes.getChunkRenderType(state);

            context.pushTransform(quad -> {
                var quadRenderType = quad.material().blendMode().blockRenderLayer;
                if (quadRenderType == null) {
                    quadRenderType = blockRenderType;
                }
                if (quadRenderType != renderType) {
                    return false;
                }
                recordSprite(quad);
                return true;
            });
            try {
                super.emitBlockQuads(level, state, pos, randomSupplier, context);
            } finally {
                context.popTransform();
            }
        }

        private void recordSprite(QuadView quad) {
            if (spriteRecorder != null) {
                var atlas = Minecraft.getInstance().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
                spriteRecorder.recordSprite(SpriteFinder.get(atlas).find(quad));
            }
        }
    }
}
