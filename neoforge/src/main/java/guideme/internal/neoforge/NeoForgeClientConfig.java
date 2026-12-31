package guideme.internal.neoforge;

import guideme.internal.ClientConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

class NeoForgeClientConfig implements ClientConfig {
    final ModConfigSpec spec;
    private final ModConfigSpec.BooleanValue adaptiveScaling;
    private final ModConfigSpec.BooleanValue showDebugGuiOverlays;
    private final ModConfigSpec.BooleanValue fullWidthLayout;
    private final ModConfigSpec.BooleanValue ignoreTranslatedGuides;
    private final ModConfigSpec.BooleanValue hideMissingRecipeErrors;

    NeoForgeClientConfig() {
        var builder = new ModConfigSpec.Builder();

        builder.push("guides");
        ignoreTranslatedGuides = builder
                .comment("Never load translated guide pages for your current language.")
                .define("ignoreTranslatedGuides", false);
        hideMissingRecipeErrors = builder
                .comment(
                        "Never show errors in guides when recipes can't be found (i.e. because they were hidden by a datapack).")
                .define("hideMissingRecipeErrors", false);
        builder.pop();

        builder.push("gui");
        adaptiveScaling = builder
                .comment(
                        "Adapt GUI scaling for the Guide screen to fix Minecraft font issues at GUI scale 1 and 3.")
                .define("adaptiveScaling", true);
        fullWidthLayout = builder
                .comment(
                        "Use the full width of the screen for the guide when it is opened.")
                .define("fullWidthLayout", true);
        builder.pop();

        builder.push("debug");
        showDebugGuiOverlays = builder
                .comment("Show debugging overlays in GUI on mouse-over.")
                .define("showDebugGuiOverlays", false);
        builder.pop();

        spec = builder.build();
    }

    /**
     * NeoForge doesn't give any value before it has read the file, but guides can be loaded before that.
     */
    private boolean get(ModConfigSpec.BooleanValue setting) {
        return spec.isLoaded() ? setting.getAsBoolean() : setting.getDefault();
    }

    @Override
    public boolean ignoreTranslatedGuides() {
        return get(ignoreTranslatedGuides);
    }

    @Override
    public boolean hideMissingRecipeErrors() {
        return get(hideMissingRecipeErrors);
    }

    @Override
    public boolean adaptiveScaling() {
        return get(adaptiveScaling);
    }

    @Override
    public boolean fullWidthLayout() {
        return get(fullWidthLayout);
    }

    @Override
    public void setFullWidthLayout(boolean fullWidth) {
        fullWidthLayout.set(fullWidth);
        spec.save();
    }

    @Override
    public boolean showDebugGuiOverlays() {
        return get(showDebugGuiOverlays);
    }
}
