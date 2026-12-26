package guideme.internal.fabric.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import guideme.internal.fabric.FabricConfigScreen;

/**
 * Only loaded by Mod Menu, if it's there.
 */
public class GuideMEModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return FabricConfigScreen::new;
    }
}
