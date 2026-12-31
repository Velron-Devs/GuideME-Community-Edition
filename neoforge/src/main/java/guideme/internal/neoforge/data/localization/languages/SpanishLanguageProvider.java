package guideme.internal.neoforge.data.localization.languages;

import guideme.internal.GuideME;
import guideme.internal.neoforge.data.localization.GuideMELanguageOrder;
import guideme.internal.neoforge.data.localization.OrderedLanguageProvider;
import net.minecraft.data.PackOutput;

/**
 * Spanish: the texts are those of Spain, and each other variant only lists what it says differently.
 */
public final class SpanishLanguageProvider extends OrderedLanguageProvider {
    public static final String SPAIN = "es_es";
    public static final String MEXICO = "es_mx";

    private final String locale;

    public SpanishLanguageProvider(PackOutput output, String locale) {
        super(output, GuideME.MOD_ID, locale, GuideMELanguageOrder.ORDER);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        addSpain();
        if (locale.equals(MEXICO)) {
            changeForMexico();
        }
    }

    private void addSpain() {
        // Guide item and key bindings
        add("item.guideme.guide", "Guía");
        add("guideme.guidebook.ItemNoGuideId", "Sin id de guía");
        add("guideme.guidebook.ItemInvalidGuideId", "Id de guía inválido: %s");

        add("key.category.guideme.category", "GuideME");
        add("key.guideme.guide", "Abrir guía para objetos");
        add("guideme.guidebook.HoldToShow", "Mantén pulsado [%s] para abrir la guía");

        // Guide screen
        add("guideme.guidebook.Search", "Buscar");
        add("guideme.guidebook.SearchNoQuery", "Escribe algo para buscar");
        add("guideme.guidebook.SearchNoResults", "Sin resultados");

        add("guideme.guidebook.HistoryGoBack", "Página anterior");
        add("guideme.guidebook.HistoryGoForward", "Página siguiente");
        add("guideme.guidebook.FullWidthView", "Vista de ancho completo");
        add("guideme.guidebook.CloseFullWidthView", "Salir de la vista de ancho completo");
        add("guideme.guidebook.Close", "Cerrar");
        add("guideme.guidebook.ContentFrom", "Contenido de");

        // Recipes, scenes and commands inside the pages
        add("guideme.guidebook.Crafting", "Fabricación");
        add("guideme.guidebook.ShapelessCrafting", "Fabricación (sin forma)");
        add("guideme.guidebook.Smelting", "Fundición");
        add("guideme.guidebook.Blasting", "Alto horno");

        add("guideme.guidebook.ShowAnnotations", "Mostrar anotaciones");
        add("guideme.guidebook.HideAnnotations", "Ocultar anotaciones");
        add("guideme.guidebook.ZoomIn", "Acercar");
        add("guideme.guidebook.ZoomOut", "Alejar");
        add("guideme.guidebook.ResetView", "Restablecer vista");

        add("guideme.guidebook.RunsCommand", "Ejecuta el comando:");
        add("guideme.guidebook.CommandOnlyWorksInSinglePlayer", "Este comando solo funciona en modo un jugador.");

        // Configuration screen
        add("guideme.configuration.title", "Configuración de GuideME");

        add("guideme.configuration.gui", "Interfaz de usuario");
        add("guideme.configuration.adaptiveScaling", "Escala adaptable de la interfaz");
        add("guideme.configuration.fullWidthLayout", "Diseño de ancho completo");

        add("guideme.configuration.guides", "Guías");
        add("guideme.configuration.ignoreTranslatedGuides", "Ignorar las traducciones de las guías");
        add("guideme.configuration.ignoreTranslatedGuides.tooltip",
                "Carga siempre la versión original de las guías de GuideME, sin importar el idioma seleccionado en la interfaz");
        add("guideme.configuration.hideMissingRecipeErrors", "Ocultar los errores de recetas no encontradas");

        add("guideme.configuration.debug", "Depuración");
        add("guideme.configuration.debug.tooltip", "Ajustes avanzados de depuración para el desarrollo de guías");
        add("guideme.configuration.showDebugGuiOverlays", "Superposiciones de depuración en la interfaz");
    }

    private void changeForMexico() {
        replace("guideme.guidebook.HoldToShow", "Mantén presionado [%s] para abrir la guía");
    }
}
