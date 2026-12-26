package guideme.scene;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;

/**
 * Forwards the methods that NeoForge adds to {@link VertexConsumer}.
 */
interface LoaderVertexConsumer extends VertexConsumer {
    VertexConsumer delegate();

    @Override
    default VertexConsumer misc(VertexFormatElement element, int... rawData) {
        delegate().misc(element, rawData);
        return this;
    }
}
