package guideme.scene.element;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * Stands in for the interface of the same name that each loader module has, which forwards the methods that the loader
 * adds to {@link LevelAccessor}. Only common/ compiles against this one, and it does not ship.
 */
interface LoaderForwardingLevel extends ServerLevelAccessor {
    LevelAccessor delegate();
}
