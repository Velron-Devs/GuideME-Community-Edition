package guideme.internal.fabric.platform;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import guideme.internal.platform.services.IClientPlatformHelper;
import guideme.internal.platform.services.SceneBlockModel;
import guideme.scene.level.GuidebookLevel;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public class FabricClientPlatformHelper implements IClientPlatformHelper {
    @Override
    public KeyMapping createGuiKeyMapping(String name, int keyCode, String category) {
        // Fabric has no contexts for keys
        return new KeyMapping(name, InputConstants.Type.KEYSYM, keyCode, category);
    }

    @Override
    public void addClientTickEndListener(Runnable listener) {
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> listener.run());
    }

    @Override
    public FluidAppearance getFluidAppearance(Fluid fluid) {
        return FabricFluids.getAppearance(FluidVariant.of(fluid));
    }

    @Override
    public List<TextureAtlasSprite> getFluidSprites(FluidState fluidState) {
        var handler = FluidRenderHandlerRegistry.INSTANCE.get(fluidState.getType());
        if (handler == null) {
            return List.of();
        }
        return Arrays.stream(handler.getFluidSprites(null, null, fluidState)).filter(Objects::nonNull).toList();
    }

    @Override
    public SceneBlockModel getBlockModel(GuidebookLevel level, BlockPos pos, BlockState blockState, BakedModel model) {
        return new FabricSceneBlockModel(level, pos.immutable(), blockState);
    }

    @Override
    public void onEntityAdded(Entity entity) {
        // Only NeoForge tells the entity
    }

    private record FabricSceneBlockModel(GuidebookLevel level, BlockPos pos,
            BlockState blockState) implements SceneBlockModel {
        @Override
        public Iterable<RenderType> getRenderTypes() {
            return List.of(ItemBlockRenderTypes.getChunkRenderType(blockState));
        }

        @Override
        public void render(RenderType renderType, PoseStack poseStack, VertexConsumer consumer) {
            Minecraft.getInstance().getBlockRenderer().renderBatched(blockState, pos, level, poseStack, consumer, true,
                    level.random);
        }
    }
}
