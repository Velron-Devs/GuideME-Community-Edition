package guideme.internal.platform.services;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

public interface IPlatformHelper {
    boolean isModLoaded(String modId);

    /**
     * @return The name of a mod as players see it, or empty if it isn't loaded.
     */
    Optional<String> getModDisplayName(String modId);

    void sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /**
     * Puts the item into the player's inventory, or drops it if there's no space.
     */
    void giveItem(ServerPlayer player, ItemStack stack);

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
