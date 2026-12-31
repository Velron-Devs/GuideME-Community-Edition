package guideme.internal.fabric.platform;

import guideme.internal.platform.services.IPlatformHelper;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.validation.DirectoryValidator;

public class FabricPlatformHelper implements IPlatformHelper {
    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public Optional<String> getModDisplayName(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(container -> container.getMetadata().getName());
    }

    @Override
    public void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        if (ServerPlayNetworking.canSend(player, payload.type())) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    @Override
    public void giveItem(ServerPlayer player, ItemStack stack) {
        // As NeoForge's ItemHandlerHelper does
        if (player.getInventory().add(stack)) {
            var random = player.level().random;
            player.level().playSound(null, player.getX(), player.getY() + 0.5, player.getZ(), SoundEvents.ITEM_PICKUP,
                    SoundSource.PLAYERS, 0.2f, ((random.nextFloat() - random.nextFloat()) * 0.7f + 1.0f) * 2.0f);
        }
        if (!stack.isEmpty()) {
            player.drop(stack, false);
        }
    }

    @Override
    public Component getFluidDisplayName(Fluid fluid) {
        return FluidVariantAttributes.getName(FluidVariant.of(fluid));
    }

    @Override
    public PackRepository createDataPackRepository() {
        var validator = new DirectoryValidator(path -> false);
        // Fabric API adds the mods' data packs to any repository that has a world's folder of data packs, so give it
        // one
        // that never finds any.
        var noWorld = new FolderRepositorySource(Path.of(""), PackType.SERVER_DATA, PackSource.WORLD, validator) {
            @Override
            public void loadPacks(Consumer<Pack> onLoad) {
            }
        };
        return new PackRepository(new ServerPacksSource(validator), noWorld);
    }

    @Override
    public List<RegistryDataLoader.RegistryData<?>> getDataPackRegistries() {
        return DynamicRegistries.getDynamicRegistries();
    }
}
