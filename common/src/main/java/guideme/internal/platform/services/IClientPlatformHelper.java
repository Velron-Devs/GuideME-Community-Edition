package guideme.internal.platform.services;

import guideme.scene.level.GuidebookLevel;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public interface IClientPlatformHelper {
    /**
     * Creates the mapping for a keyboard key that is only used while a screen is open, so that it doesn't conflict with
     * keys used in the world.
     */
    KeyMapping createGuiKeyMapping(String name, int keyCode, KeyMapping.Category category);

    /**
     * Calls the listener at the end of every client tick, from now on.
     */
    void addClientTickEndListener(Runnable listener);

    /**
     * @return How a fluid looks in the user interface.
     */
    FluidAppearance getFluidAppearance(Fluid fluid);

    /**
     * Draws a fluid that is in a scene.
     */
    void renderFluid(FluidRenderer renderer, FluidStateModelSet models, GuidebookLevel level, BlockPos pos,
            BlockState blockState, FluidState fluidState, FluidRenderer.Output output);

    /**
     * @return The fluids that a slot of a recipe shows. Plain Minecraft has no such slots.
     */
    List<Fluid> getFluids(SlotDisplay display, ContextMap context);

    /**
     * Called after an entity was added to a scene.
     */
    void onEntityAdded(Entity entity);

    /**
     * @return What the client needs to know about a server, for a connection that leads nowhere.
     */
    CommonListenerCookie createListenerCookie(RegistryAccess.Frozen registries);

    /**
     * @param tintColor ARGB
     */
    record FluidAppearance(TextureAtlasSprite sprite, int tintColor) {
    }
}
