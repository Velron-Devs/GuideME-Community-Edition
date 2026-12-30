package guideme;

import guideme.internal.fabric.GuideMEFabric;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * For the tests that need Minecraft's registries. Each loader has its own.
 */
public class MinecraftExtension implements BeforeAllCallback {
    private static boolean started;

    @Override
    public synchronized void beforeAll(ExtensionContext context) {
        if (started) {
            return;
        }
        started = true;
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        // Fabric Loader doesn't run the entry points in tests
        new GuideMEFabric().onInitialize();
    }
}
