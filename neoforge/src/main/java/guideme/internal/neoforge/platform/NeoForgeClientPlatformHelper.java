package guideme.internal.neoforge.platform;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import guideme.internal.platform.services.IClientPlatformHelper;
import guideme.scene.level.GuidebookLevel;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ServerLinks;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.display.FluidStackContentsFactory;
import net.neoforged.neoforge.network.connection.ConnectionType;

public class NeoForgeClientPlatformHelper implements IClientPlatformHelper {
    @Override
    public KeyMapping createGuiKeyMapping(String name, int keyCode, KeyMapping.Category category) {
        return new KeyMapping(name, KeyConflictContext.GUI, InputConstants.Type.KEYSYM, keyCode, category);
    }

    @Override
    public void addClientTickEndListener(Runnable listener) {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post evt) -> listener.run());
    }

    @Override
    public FluidAppearance getFluidAppearance(Fluid fluid) {
        return NeoForgeFluids.getAppearance(new FluidStack(fluid, 1));
    }

    @Override
    public void renderFluid(FluidRenderer renderer, FluidStateModelSet models, GuidebookLevel level, BlockPos pos,
            BlockState blockState, FluidState fluidState, FluidRenderer.Output output) {
        var customRenderer = models.get(fluidState).customRenderer();
        if (customRenderer == null
                || !customRenderer.renderFluid(renderer, fluidState, level, pos, output, blockState)) {
            renderer.tesselate(level, pos, output, blockState, fluidState);
        }
    }

    @Override
    public List<Fluid> getFluids(SlotDisplay display, ContextMap context) {
        return display.resolve(context, FluidStackContentsFactory.INSTANCE).map(FluidStack::getFluid).toList();
    }

    @Override
    public void onEntityAdded(Entity entity) {
        entity.onAddedToLevel();
    }

    @Override
    public CommonListenerCookie createListenerCookie(RegistryAccess.Frozen registries) {
        return new CommonListenerCookie(
                new LevelLoadTracker(),
                new GameProfile(UUID.randomUUID(), "Site Exporter"),
                new WorldSessionTelemetryManager((eventType, propertyAdder) -> {
                }, false, null, null),
                registries,
                FeatureFlags.VANILLA_SET,
                null,
                null,
                null,
                Map.of(),
                null,
                Map.of(),
                new ServerLinks(List.of()),
                Map.of(),
                false,
                ConnectionType.NEOFORGE);
    }
}
