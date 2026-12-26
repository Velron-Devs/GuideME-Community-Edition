package guideme.internal.platform.services;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;

/**
 * The model of a block at a position of a scene, with everything the loader needs to draw it.
 */
public interface SceneBlockModel {
    /**
     * @return The render types that the model has geometry in.
     */
    Iterable<RenderType> getRenderTypes();

    /**
     * Draws the geometry that the model has in one of its render types.
     */
    void render(RenderType renderType, PoseStack poseStack, VertexConsumer consumer);
}
