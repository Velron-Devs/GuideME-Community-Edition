package guideme.internal;

import guideme.Guide;
import guideme.PageAnchor;
import guideme.color.LightDarkMode;
import guideme.internal.screen.GlobalInMemoryHistory;
import guideme.internal.screen.GuideNavigation;
import guideme.internal.search.GuideSearch;
import guideme.internal.util.Lazy;
import guideme.navigation.NavigationNode;
import guideme.scene.GuidebookLevelRenderer;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The client side that every loader shares. Each loader's client entry point creates it and forwards its events.
 */
public final class GuideMEClient {
    private static final Logger LOG = LoggerFactory.getLogger(GuideMEClient.class);

    public static final KeyMapping.Category KEYBIND_CATEGORY = new KeyMapping.Category(GuideME.makeId("category"));

    private static GuideMEClient INSTANCE;

    public static final Identifier GUIDE_CLICK_ID = GuideME.makeId("guide.click");
    public static SoundEvent GUIDE_CLICK_EVENT = SoundEvent.createVariableRangeEvent(GUIDE_CLICK_ID);

    private final GuideSearch search = new GuideSearch();

    private final ClientConfig clientConfig;

    private RecipeMap recipeMap = RecipeMap.EMPTY;
    private Set<RecipeType<?>> availableRecipeTypes = Set.of();

    public GuideMEClient(ClientConfig clientConfig) {
        INSTANCE = this;
        GuideME.PROXY = new GuideMEClientProxy();
        this.clientConfig = clientConfig;
    }

    /**
     * Called at the start of every client tick.
     */
    public void tick() {
        search.processWork();
        processDevWatchers();
    }

    /**
     * Called when the server has sent its recipes.
     *
     * @param types The types that the server sends recipes of, even if it has none.
     */
    public void onReceiveRecipes(RecipeMap recipes, Set<RecipeType<?>> types) {
        recipeMap = recipes;
        availableRecipeTypes = Set.copyOf(types);
    }

    public void onPlayerConnect() {
        invalidateNavigationIcons();
    }

    public void onPlayerDisconnect() {
        recipeMap = RecipeMap.EMPTY;
        availableRecipeTypes = Set.of();
        invalidateNavigationIcons();
        GuidebookLevelRenderer.getInstance().clearCache();
    }

    /**
     * Navigation icons are item stacks, which can only be created while the dynamic registries are available (i.e.
     * while connected to a world). Drop the cached icons whenever that changes.
     */
    private static void invalidateNavigationIcons() {
        for (var guide : GuideRegistry.getAll()) {
            invalidateNavigationIcons(guide.getNavigationTree().getRootNodes());
        }
    }

    private static void invalidateNavigationIcons(List<NavigationNode> nodes) {
        for (var node : nodes) {
            if (node.iconFactory() instanceof Lazy<?> icon) {
                icon.invalidate();
            }
            invalidateNavigationIcons(node.children());
        }
    }

    private void processDevWatchers() {
        for (var guide : GuideRegistry.getAll()) {
            guide.tick();
        }
    }

    public static LightDarkMode currentLightDarkMode() {
        return LightDarkMode.LIGHT_MODE;
    }

    public static GuideMEClient instance() {
        return Objects.requireNonNull(INSTANCE, "Mod is not initialized");
    }

    public boolean isShowDebugGuiOverlays() {
        return clientConfig.showDebugGuiOverlays();
    }

    public boolean isAdaptiveScalingEnabled() {
        return clientConfig.adaptiveScaling();
    }

    public boolean isIgnoreTranslatedGuides() {
        return clientConfig.ignoreTranslatedGuides();
    }

    public boolean isHideMissingRecipeErrors() {
        return clientConfig.hideMissingRecipeErrors();
    }

    public boolean isFullWidthLayout() {
        return clientConfig.fullWidthLayout();
    }

    public void setFullWidthLayout(boolean fullWidth) {
        if (fullWidth != isFullWidthLayout()) {
            clientConfig.setFullWidthLayout(fullWidth);
            var minecraft = Minecraft.getInstance();
            var screen = minecraft.screen;
            if (screen != null) {
                var window = minecraft.getWindow();
                screen.resize(window.getGuiScaledWidth(), window.getGuiScaledHeight());
            }
        }
    }

    public static boolean openGuideAtPreviousPage(Guide guide, Identifier initialPage) {
        try {
            var history = GlobalInMemoryHistory.get(guide);
            var historyPage = history.current();
            if (historyPage.isPresent()) {
                GuideNavigation.navigateTo(guide, historyPage.get());
            } else {
                GuideNavigation.navigateTo(guide, PageAnchor.page(initialPage));
            }
            return true;
        } catch (Exception e) {
            LOG.error("Failed to open guide.", e);
            return false;
        }
    }

    public static boolean openGuideAtAnchor(Guide guide, PageAnchor anchor) {
        try {
            GuideNavigation.navigateTo(guide, anchor);
            return true;
        } catch (Exception e) {
            LOG.error("Failed to open guide at {}.", anchor, e);
            return false;
        }
    }

    public GuideSearch getSearch() {
        return search;
    }

    public RecipeMap getRecipeMap() {
        return recipeMap;
    }

    public boolean isRecipeTypeAvailable(RecipeType<?> recipeType) {
        return availableRecipeTypes.contains(recipeType);
    }
}
