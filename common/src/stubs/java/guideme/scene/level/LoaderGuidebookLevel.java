package guideme.scene.level;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;

/**
 * Stands in for the class of the same name that each loader module has, with the methods of {@link Level} that are
 * different on each loader. Only common/ compiles against this one, and it does not ship.
 */
abstract class LoaderGuidebookLevel extends Level {
    protected LoaderGuidebookLevel(WritableLevelData levelData, ResourceKey<Level> dimension,
            RegistryAccess registryAccess, Holder<DimensionType> dimensionType, boolean isClientSide, boolean isDebug,
            long biomeZoomSeed, int maxChainedNeighborUpdates) {
        super(levelData, dimension, registryAccess, dimensionType, isClientSide, isDebug, biomeZoomSeed,
                maxChainedNeighborUpdates);
    }

    @Override
    public Collection<EnderDragonPart> dragonParts() {
        return List.of();
    }
}
