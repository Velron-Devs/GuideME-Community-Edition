package guideme.scene.level;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelDataManager;
import org.jetbrains.annotations.Nullable;

/**
 * The methods of {@link Level} that are different on NeoForge.
 */
abstract class LoaderGuidebookLevel extends Level {
    private final ModelDataManager modelDataManager = new ModelDataManager(this);

    protected LoaderGuidebookLevel(WritableLevelData levelData, ResourceKey<Level> dimension,
            RegistryAccess registryAccess, Holder<DimensionType> dimensionType, boolean isClientSide, boolean isDebug,
            long biomeZoomSeed, int maxChainedNeighborUpdates) {
        super(levelData, dimension, registryAccess, dimensionType, isClientSide, isDebug, biomeZoomSeed,
                maxChainedNeighborUpdates);
    }

    @Override
    public Collection<PartEntity<?>> dragonParts() {
        return List.of();
    }

    @Override
    public ModelData getModelData(BlockPos pos) {
        // Query the block entity directly. modelDataManager only knows about
        // BEs that requested a refresh, so it misses BEs placed via structures
        var blockEntity = getBlockEntity(pos);
        if (blockEntity != null && !blockEntity.isRemoved()) {
            return blockEntity.getModelData();
        }
        return ModelData.EMPTY;
    }

    @Override
    public @Nullable ModelDataManager getModelDataManager() {
        return modelDataManager;
    }
}
