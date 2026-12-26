package guideme.internal;

import guideme.internal.item.GuideItem;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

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
    public static final Supplier<GuideItem> GUIDE_ITEM = () -> (GuideItem) BuiltInRegistries.ITEM.get(GuideItem.ID);

    /**
     * Attaches the guide ID to a generic guide item.
     */
    public static final DataComponentType<ResourceLocation> GUIDE_ID_COMPONENT = DataComponentType
            .<ResourceLocation>builder()
            .networkSynchronized(ResourceLocation.STREAM_CODEC)
            .persistent(ResourceLocation.CODEC)
            .build();

    private GuideME() {
    }

    public static ResourceLocation makeId(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
