package guideme.internal.neoforge.data.localization;

import guideme.internal.GuideME;
import guideme.internal.GuidebookText;
import guideme.internal.data.LocalizationEnum;
import java.util.Map;
import net.minecraft.data.PackOutput;

/**
 * English. The order of the texts is in {@link GuideMELanguageOrder}.
 */
public final class GuideMELanguageProvider extends OrderedLanguageProvider {
    public GuideMELanguageProvider(PackOutput gen) {
        super(gen, GuideME.MOD_ID, "en_us", GuideMELanguageOrder.ORDER);
    }

    @Override
    protected void addTranslations() {
        addEnum(GuidebookText.class);

        add("item.guideme.guide", "Guide");

        add("key.category.guideme.category", "GuideME");
        add("key.guideme.guide", "Open Guide for Items");

        addConfigTranslations();
    }

    private void addConfigTranslations() {
        var translations = Map.of(
                "guides", "Guides",
                "ignoreTranslatedGuides", "Ignore Guide Translations",
                "ignoreTranslatedGuides.tooltip",
                "Always load the original version of GuideME guides, regardless of the currently selected UI language",
                "title", "GuideME Configuration",
                "gui", "User Interface",
                "debug", "Debug",
                "debug.tooltip", "Advanced Debugging Settings for Guide development",
                "adaptiveScaling", "Adaptive UI Scaling",
                "fullWidthLayout", "Full Width Layout",
                "showDebugGuiOverlays", "Debug GUI Overlays");
        for (var entry : translations.entrySet()) {
            add("guideme.configuration." + entry.getKey(), entry.getValue());
        }
        add("guideme.configuration.hideMissingRecipeErrors", "Hide Missing Recipe Errors");
    }

    public <T extends Enum<T> & LocalizationEnum> void addEnum(Class<T> localizedEnum) {
        for (var enumConstant : localizedEnum.getEnumConstants()) {
            add(enumConstant.getTranslationKey(), enumConstant.getEnglishText());
        }
    }
}
