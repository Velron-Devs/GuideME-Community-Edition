package guideme;

import guideme.internal.ClientConfig;
import guideme.internal.GuideMEClient;
import guideme.internal.fabric.GuideMEFabric;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.mockito.Mockito;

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
        // Images are looked up with the client's settings
        new GuideMEClient(Mockito.mock(ClientConfig.class));
        // Items only have their components once a world's data was loaded
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createLookup())
                .forEach(DataComponentInitializers.PendingComponents::apply);
    }
}
