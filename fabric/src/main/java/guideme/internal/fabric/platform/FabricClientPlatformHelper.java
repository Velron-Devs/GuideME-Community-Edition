package guideme.internal.fabric.platform;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import guideme.internal.platform.services.IClientPlatformHelper;
import guideme.scene.level.GuidebookLevel;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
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

public class FabricClientPlatformHelper implements IClientPlatformHelper {
    @Override
    public KeyMapping createGuiKeyMapping(String name, int keyCode, KeyMapping.Category category) {
        return new KeyMapping(name, InputConstants.Type.KEYSYM, keyCode, category);
    }

    @Override
    public void addClientTickEndListener(Runnable listener) {
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> listener.run());
    }

    @Override
    public FluidAppearance getFluidAppearance(Fluid fluid) {
        return FabricFluids.getAppearance(FluidVariant.of(fluid));
    }

    @Override
    public void renderFluid(FluidRenderer renderer, FluidStateModelSet models, GuidebookLevel level, BlockPos pos,
            BlockState blockState, FluidState fluidState, FluidRenderer.Output output) {
        renderer.tesselate(level, pos, output, blockState, fluidState);
    }

    @Override
    public List<Fluid> getFluids(SlotDisplay display, ContextMap context) {
        return List.of();
    }

    @Override
    public void onEntityAdded(Entity entity) {
        // Only NeoForge tells the entity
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
                false);
    }
}
