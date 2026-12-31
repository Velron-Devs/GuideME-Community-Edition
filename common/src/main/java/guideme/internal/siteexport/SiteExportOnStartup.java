package guideme.internal.siteexport;

import guideme.internal.GuideOnStartup;
import guideme.internal.GuideRegistry;
import guideme.internal.platform.ClientServices;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.resources.Identifier;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for exporting a Guide on startup and then exiting the game.
 */
public final class SiteExportOnStartup {
    private static final Logger LOG = LoggerFactory.getLogger(SiteExportOnStartup.class);

    private SiteExportOnStartup() {
    }

    public static void init() {
        var guidesToExport = getGuidesToExport();

        if (!guidesToExport.isEmpty()) {
            var started = new MutableBoolean();
            ClientServices.CLIENT.addClientTickEndListener(() -> {
                if (started.booleanValue() || Minecraft.getInstance().getOverlay() instanceof LoadingOverlay) {
                    return; // Already done, or still loading
                }
                started.setTrue();

                GuideOnStartup.runDatapackReload();

                for (var entry : guidesToExport.entrySet()) {
                    var guide = GuideRegistry.getById(entry.getKey());
                    if (guide == null) {
                        LOG.error("Cannot export guide '{}' since it does not exist.", entry.getKey());
                        System.exit(1);
                    }

                    Path outputFolder = entry.getValue();
                    try {
                        new SiteExporter(Minecraft.getInstance(), outputFolder, guide).export();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        System.exit(1);
                    }
                }
                Minecraft.getInstance().stop();
            });
        }
    }

    private static Map<Identifier, Path> getGuidesToExport() {
        var guideIdsString = System.getProperty("guideme.exportOnStartupAndExit");

        if (guideIdsString == null) {
            return Map.of();
        }

        var guidesToExport = new HashMap<Identifier, Path>();
        for (String unparsedResourceId : guideIdsString.split(",")) {
            var guideId = Identifier.parse(unparsedResourceId);
            String destinationPropertyName = "guideme.exportDestination." + guideId.getNamespace() + "."
                    + guideId.getPath();
            var destinationDirectory = System.getProperty(destinationPropertyName);
            if (destinationDirectory == null) {
                throw new RuntimeException("When exporting GuideME guide " + guideId
                        + " also set a destination directory using system property " + destinationPropertyName);
            }
            guidesToExport.put(guideId, Paths.get(destinationDirectory));
        }
        return guidesToExport;
    }

}
