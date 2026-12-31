package guideme.internal.neoforge.data.localization;

/**
 * The order of GuideME's language files. Give the keys of new texts a place here, next to the ones they belong with.
 */
public final class GuideMELanguageOrder {
    public static final LanguageOrder ORDER = new LanguageOrder();

    // spotless:off
    static {
        ORDER.section("items", "Guide item and key bindings");
        ORDER.group(
                "item.guideme.guide",
                "guideme.guidebook.ItemNoGuideId",
                "guideme.guidebook.ItemInvalidGuideId");
        ORDER.group(
                "key.category.guideme.category",
                "key.guideme.guide",
                "guideme.guidebook.HoldToShow");

        ORDER.section("screen", "Guide screen");
        ORDER.group(
                "guideme.guidebook.Search",
                "guideme.guidebook.SearchNoQuery",
                "guideme.guidebook.SearchNoResults");
        ORDER.group(
                "guideme.guidebook.HistoryGoBack",
                "guideme.guidebook.HistoryGoForward",
                "guideme.guidebook.FullWidthView",
                "guideme.guidebook.CloseFullWidthView",
                "guideme.guidebook.Close",
                "guideme.guidebook.ContentFrom");

        ORDER.section("pages", "Recipes, scenes and commands inside the pages");
        ORDER.group(
                "guideme.guidebook.Crafting",
                "guideme.guidebook.ShapelessCrafting",
                "guideme.guidebook.Smelting",
                "guideme.guidebook.Blasting");
        ORDER.group(
                "guideme.guidebook.ShowAnnotations",
                "guideme.guidebook.HideAnnotations",
                "guideme.guidebook.ZoomIn",
                "guideme.guidebook.ZoomOut",
                "guideme.guidebook.ResetView");
        ORDER.group(
                "guideme.guidebook.RunsCommand",
                "guideme.guidebook.CommandOnlyWorksInSinglePlayer");

        ORDER.section("configuration", "Configuration screen");
        ORDER.group(
                "guideme.configuration.title");
        ORDER.group(
                "guideme.configuration.gui",
                "guideme.configuration.adaptiveScaling",
                "guideme.configuration.fullWidthLayout");
        ORDER.group(
                "guideme.configuration.guides",
                "guideme.configuration.ignoreTranslatedGuides",
                "guideme.configuration.ignoreTranslatedGuides.tooltip",
                "guideme.configuration.hideMissingRecipeErrors");
        ORDER.group(
                "guideme.configuration.debug",
                "guideme.configuration.debug.tooltip",
                "guideme.configuration.showDebugGuiOverlays");
    }
    // spotless:on

    private GuideMELanguageOrder() {
    }
}
