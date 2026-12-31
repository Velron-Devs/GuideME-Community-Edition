package guideme.internal.fabric;

import guideme.internal.GuideME;
import guideme.internal.command.GuideCommand;
import guideme.internal.command.GuideIdArgument;
import guideme.internal.command.PageAnchorArgument;
import guideme.internal.item.GuideItem;
import guideme.internal.network.OpenGuideRequest;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class GuideMEFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, GuideME.makeId("guide_id"),
                GuideME.GUIDE_ID_COMPONENT);
        Registry.register(BuiltInRegistries.ITEM, GuideItem.ID,
                new GuideItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, GuideItem.ID))));

        ArgumentTypeRegistry.registerArgumentType(GuideME.makeId("guide_id"), GuideIdArgument.class,
                SingletonArgumentInfo.contextFree(GuideIdArgument::argument));
        ArgumentTypeRegistry.registerArgumentType(GuideME.makeId("page_anchor"), PageAnchorArgument.class,
                SingletonArgumentInfo.contextFree(PageAnchorArgument::argument));

        PayloadTypeRegistry.clientboundPlay().register(OpenGuideRequest.TYPE, OpenGuideRequest.STREAM_CODEC);

        CommandRegistrationCallback.EVENT
                .register((dispatcher, registryAccess, environment) -> GuideCommand.register(dispatcher));

        syncVanillaRecipes();
    }

    /**
     * Clients no longer get the recipes unless a mod asks for them. Fabric API goes by serializer and not by type, so
     * recipes that another mod adds with a serializer of its own are only known if that mod asks for them.
     */
    private static void syncVanillaRecipes() {
        for (var serializer : BuiltInRegistries.RECIPE_SERIALIZER) {
            var id = BuiltInRegistries.RECIPE_SERIALIZER.getKey(serializer);
            if (id != null && id.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
                RecipeSynchronization.synchronizeRecipeSerializer(serializer);
            }
        }
    }
}
