package guideme.internal.platform.services;

import guideme.scene.level.GuidebookLevel;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public interface IClientPlatformHelper {
    /**
     * Creates the mapping for a keyboard key that is only used while a screen is open, so that it doesn't conflict with
     * keys used in the world.
     */
    KeyMapping createGuiKeyMapping(String name, int keyCode, String category);

    /**
     * Calls the listener at the end of every client tick, from now on.
     */
    void addClientTickEndListener(Runnable listener);

    /**
     * @return How a fluid looks in the user interface.
     */
    FluidAppearance getFluidAppearance(Fluid fluid);

    /**
     * @return The sprites that a fluid in the world is drawn with.
     */
    List<TextureAtlasSprite> getFluidSprites(FluidState fluidState);

    SceneBlockModel getBlockModel(GuidebookLevel level, BlockPos pos, BlockState blockState, BakedModel model);

    /**
     * Called after an entity was added to a scene.
     */
    void onEntityAdded(Entity entity);

    /**
     * @param tintColor ARGB
     */
    record FluidAppearance(TextureAtlasSprite sprite, int tintColor) {
    }
}
