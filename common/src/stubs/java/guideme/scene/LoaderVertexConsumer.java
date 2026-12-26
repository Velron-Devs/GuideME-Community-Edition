package guideme.scene;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Stands in for the interface of the same name that each loader module has, which forwards the methods that the loader
 * adds to {@link VertexConsumer}. Only common/ compiles against this one, and it does not ship.
 */
interface LoaderVertexConsumer extends VertexConsumer {
    VertexConsumer delegate();
}
