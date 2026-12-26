package guideme.internal;

/**
 * The player's settings, which each loader stores its own way.
 */
public interface ClientConfig {
    /**
     * Never load translated guide pages for the current language.
     */
    boolean ignoreTranslatedGuides();

    /**
     * Never show errors in guides when recipes can't be found (i.e. because they were hidden by a datapack).
     */
    boolean hideMissingRecipeErrors();

    /**
     * Adapt GUI scaling for the Guide screen to fix Minecraft font issues at GUI scale 1 and 3.
     */
    boolean adaptiveScaling();

    /**
     * Use the full width of the screen for the guide when it is opened.
     */
    boolean fullWidthLayout();

    /**
     * Changes {@link #fullWidthLayout()} and saves it.
     */
    void setFullWidthLayout(boolean fullWidth);

    /**
     * Show debugging overlays in GUI on mouse-over.
     */
    boolean showDebugGuiOverlays();
}
