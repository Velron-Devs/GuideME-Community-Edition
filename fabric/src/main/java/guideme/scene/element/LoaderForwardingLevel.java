package guideme.scene.element;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * Forwards the methods that Fabric API adds to {@link LevelAccessor}.
 */
interface LoaderForwardingLevel extends ServerLevelAccessor {
    LevelAccessor delegate();

    @Override
    default @Nullable Object getBlockEntityRenderData(BlockPos pos) {
        return delegate().getBlockEntityRenderData(pos);
    }
}
