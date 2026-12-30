package guideme;

import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * For the tests that need Minecraft's registries. Each loader has its own.
 */
public class MinecraftExtension implements BeforeAllCallback {
    @Override
    public void beforeAll(ExtensionContext context) {
        EphemeralTestServerProvider.grabServer();
    }
}
