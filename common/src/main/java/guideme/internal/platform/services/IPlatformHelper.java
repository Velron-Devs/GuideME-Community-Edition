package guideme.internal.platform.services;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.material.Fluid;

public interface IPlatformHelper {
    boolean isModLoaded(String modId);

    /**
     * @return The name of a mod as players see it, or empty if it isn't loaded.
     */
    Optional<String> getModDisplayName(String modId);

    Optional<String> getModVersion(String modId);

    /**
     * Does nothing if the player has no GuideME to receive it.
     */
    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    Component getFluidDisplayName(Fluid fluid);

    /**
     * @return The data packs of Minecraft and of the mods, to load them without a world.
     */
    PackRepository createDataPackRepository();

    /**
     * @return The registries loaded from data packs, including the ones added by mods.
     */
    List<RegistryDataLoader.RegistryData<?>> getDataPackRegistries();
}
