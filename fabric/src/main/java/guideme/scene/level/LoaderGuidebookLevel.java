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
 * The methods of {@link Level} that are different on Fabric: none beyond those of Minecraft itself.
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
