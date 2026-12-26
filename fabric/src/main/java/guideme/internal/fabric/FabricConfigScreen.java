package guideme.internal.fabric;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

/**
 * NeoForge makes one by itself.
 */
public class FabricConfigScreen extends OptionsSubScreen {
    private static final String PREFIX = "guideme.configuration.";

    private final FabricClientConfig config = FabricClientConfig.instance();

    public FabricConfigScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable(PREFIX + "title"));
    }

    @Override
    protected void addOptions() {
        list.addBig(option("ignoreTranslatedGuides", config.ignoreTranslatedGuides,
                value -> config.ignoreTranslatedGuides = value));
        list.addBig(option("hideMissingRecipeErrors", config.hideMissingRecipeErrors,
                value -> config.hideMissingRecipeErrors = value));
        list.addBig(option("adaptiveScaling", config.adaptiveScaling, value -> config.adaptiveScaling = value));
        list.addBig(option("fullWidthLayout", config.fullWidthLayout, value -> config.fullWidthLayout = value));
        list.addBig(option("showDebugGuiOverlays", config.showDebugGuiOverlays,
                value -> config.showDebugGuiOverlays = value));
    }

    private static OptionInstance<Boolean> option(String name, boolean value, BooleanConsumer setter) {
        var tooltipKey = PREFIX + name + ".tooltip";
        OptionInstance.TooltipSupplier<Boolean> tooltip = Language.getInstance().has(tooltipKey)
                ? OptionInstance.cachedConstantTooltip(Component.translatable(tooltipKey))
                : OptionInstance.noTooltip();
        return OptionInstance.createBoolean(PREFIX + name, tooltip, value, setter::accept);
    }

    @Override
    public void removed() {
        config.save();
    }
}
