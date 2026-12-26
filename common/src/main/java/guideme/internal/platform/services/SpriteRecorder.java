package guideme.internal.platform.services;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Implemented by the vertex consumers that need to know the sprites of the geometry they are given. Models that write
 * their vertices one by one, instead of passing whole quads, have to say which sprites they use.
 */
public interface SpriteRecorder {
    void recordSprite(TextureAtlasSprite sprite);
}
