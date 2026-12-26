package guideme.scene;

import guideme.internal.platform.Services;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SodiumCompat {
    private static final Logger LOG = LoggerFactory.getLogger(SodiumCompat.class);

    @Nullable
    private static final MethodHandle METHOD_HANDLE;

    static {
        MethodHandle handle = null;
        try {
            var spriteUtil = Class.forName("net.caffeinemc.mods.sodium.api.texture.SpriteUtil");
            var instance = spriteUtil.getField("INSTANCE").get(null);
            handle = MethodHandles.lookup().findVirtual(
                    spriteUtil,
                    "markSpriteActive",
                    MethodType.methodType(void.class, TextureAtlasSprite.class))
                    .bindTo(instance);
            LOG.info("Loaded Sodium active sprite compat.");
        } catch (ReflectiveOperationException | LinkageError e) {
            if (Services.PLATFORM.isModLoaded("sodium")) {
                LOG.error("Failed to load Sodium active sprite compat.", e);
            }
        }

        METHOD_HANDLE = handle;
    }

    public static void markSpriteActive(TextureAtlasSprite sprite) {
        if (sprite != null && METHOD_HANDLE != null) {
            try {
                METHOD_HANDLE.invokeExact(sprite);
            } catch (Throwable e) {
                throw new RuntimeException("Failed to invoke SpriteUtil#markSpriteActive", e);
            }
        }
    }
}
