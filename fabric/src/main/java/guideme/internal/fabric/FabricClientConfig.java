package guideme.internal.fabric;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import guideme.internal.ClientConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The settings, in config/guideme.json. The names and defaults are the ones of NeoForge's guideme.toml.
 */
public final class FabricClientConfig implements ClientConfig {
    private static final Logger LOG = LoggerFactory.getLogger(FabricClientConfig.class);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("guideme.json");

    private static FabricClientConfig instance;

    boolean ignoreTranslatedGuides = false;
    boolean hideMissingRecipeErrors = false;
    boolean adaptiveScaling = true;
    boolean fullWidthLayout = true;
    boolean showDebugGuiOverlays = false;

    private FabricClientConfig() {
    }

    public static synchronized FabricClientConfig instance() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static FabricClientConfig load() {
        if (Files.exists(FILE)) {
            try {
                var config = GSON.fromJson(Files.readString(FILE), FabricClientConfig.class);
                if (config != null) {
                    return config;
                }
            } catch (IOException | JsonParseException e) {
                // Not overwritten, so that a typo doesn't lose the other settings
                LOG.error("Failed to read {}, using the default settings.", FILE, e);
                return new FabricClientConfig();
            }
        }

        var config = new FabricClientConfig();
        config.save();
        return config;
    }

    void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this) + "\n");
        } catch (IOException e) {
            LOG.error("Failed to save {}.", FILE, e);
        }
    }

    @Override
    public boolean ignoreTranslatedGuides() {
        return ignoreTranslatedGuides;
    }

    @Override
    public boolean hideMissingRecipeErrors() {
        return hideMissingRecipeErrors;
    }

    @Override
    public boolean adaptiveScaling() {
        return adaptiveScaling;
    }

    @Override
    public boolean fullWidthLayout() {
        return fullWidthLayout;
    }

    @Override
    public void setFullWidthLayout(boolean fullWidth) {
        fullWidthLayout = fullWidth;
        save();
    }

    @Override
    public boolean showDebugGuiOverlays() {
        return showDebugGuiOverlays;
    }
}
