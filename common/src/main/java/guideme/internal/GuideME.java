package guideme.internal;

import guideme.internal.item.GuideItem;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * What every loader shares. Each loader's entry point registers the item, the component, the command arguments, the
 * commands and the network packet.
 */
public final class GuideME {
    static GuideMEProxy PROXY = new GuideMEServerProxy();

    public static final String MOD_ID = "guideme";

    /**
     * The registered item. Only available once the loader has registered it.
     */
    public static final Supplier<GuideItem> GUIDE_ITEM = () -> (GuideItem) BuiltInRegistries.ITEM
            .getValue(GuideItem.ID);

    /**
     * Attaches the guide ID to a generic guide item.
     */
    public static final DataComponentType<Identifier> GUIDE_ID_COMPONENT = DataComponentType
            .<Identifier>builder()
            .networkSynchronized(Identifier.STREAM_CODEC)
            .persistent(Identifier.CODEC)
            .build();

    private GuideME() {
    }

    public static Identifier makeId(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    /**
     * The recipe types that have a default handler (see {@code VanillaRecipes}). Clients only know the recipes that the
     * server is asked to send. A method, since the types only exist once the game has started.
     */
    public static List<RecipeType<?>> getSyncedRecipeTypes() {
        return List.of(
                RecipeType.CRAFTING,
                RecipeType.BLASTING,
                RecipeType.SMELTING,
                RecipeType.SMITHING,
                RecipeType.SMOKING,
                RecipeType.CAMPFIRE_COOKING,
                RecipeType.STONECUTTING);
    }
}
