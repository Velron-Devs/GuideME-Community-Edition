package guideme.scene.element;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/**
 * Forwards the methods that NeoForge adds to {@link LevelAccessor}.
 */
interface LoaderForwardingLevel extends ServerLevelAccessor {
    LevelAccessor delegate();

    @Override
    default boolean isAreaLoaded(BlockPos center, int range) {
        return delegate().isAreaLoaded(center, range);
    }

    @Override
    default @Nullable AuxiliaryLightManager getAuxLightManager(BlockPos pos) {
        return delegate().getAuxLightManager(pos);
    }

    @Override
    default @Nullable AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
        return delegate().getAuxLightManager(pos);
    }

    @Override
    default ModelData getModelData(BlockPos pos) {
        return delegate().getModelData(pos);
    }
}
