package guideme.scene;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Fabric adds nothing to {@link VertexConsumer}.
 */
interface LoaderVertexConsumer extends VertexConsumer {
    VertexConsumer delegate();
}
