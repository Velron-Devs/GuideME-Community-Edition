package guideme.internal.neoforge.platform;

import guideme.internal.platform.services.IPlatformHelper;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DataPackRegistriesHooks;
import net.neoforged.neoforge.resource.ResourcePackLoader;

public class NeoForgePlatformHelper implements IPlatformHelper {
    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Optional<String> getModDisplayName(String modId) {
        return ModList.get().getModContainerById(modId).map(container -> container.getModInfo().getDisplayName());
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (player.connection.hasChannel(payload)) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    @Override
    public void giveItem(ServerPlayer player, ItemStack stack) {
        ItemHandlerHelper.giveItemToPlayer(player, stack);
    }

    @Override
    public Component getFluidDisplayName(Fluid fluid) {
        return new FluidStack(fluid, 1).getHoverName();
    }

    @Override
    public PackRepository createDataPackRepository() {
        var packRepository = new PackRepository(new ServerPacksSource(new DirectoryValidator(path -> false)));
        // This fires AddPackFindersEvent but it's probably ok.
        ResourcePackLoader.populatePackRepository(packRepository, PackType.SERVER_DATA, true);
        return packRepository;
    }

    @Override
    public List<RegistryDataLoader.RegistryData<?>> getDataPackRegistries() {
        return DataPackRegistriesHooks.getDataPackRegistries();
    }
}
