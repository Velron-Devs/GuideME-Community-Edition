package guideme.internal.fabric;

import guideme.internal.GuideME;
import guideme.internal.GuideMEClient;
import guideme.internal.GuideOnStartup;
import guideme.internal.GuideReloadListener;
import guideme.internal.command.GuideClientCommand;
import guideme.internal.command.StructureCommands;
import guideme.internal.hotkey.OpenGuideHotkey;
import guideme.internal.item.GuideItemDispatchUnbaked;
import guideme.internal.network.OpenGuideRequest;
import guideme.internal.scene.ScenePictureInPictureRenderer;
import guideme.internal.siteexport.ExportFeedbackSink;
import guideme.internal.siteexport.SiteExportOnStartup;
import java.util.HashSet;
import java.util.function.UnaryOperator;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.item.ItemModels;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

/**
 * Three things that NeoForge has an event for are mixins here: the item tooltip, the stitched atlas and the opening
 * screen (see {@link guideme.internal.fabric.mixin}).
 */
public class GuideMEFabricClient implements ClientModInitializer {
    @Nullable
    private static UnaryOperator<Screen> screenReplacer;

    @Override
    public void onInitializeClient() {
        var client = new GuideMEClient(FabricClientConfig.instance());

        Registry.register(BuiltInRegistries.SOUND_EVENT, GuideMEClient.GUIDE_CLICK_ID,
                GuideMEClient.GUIDE_CLICK_EVENT);

        KeyMappingHelper.registerKeyMapping(OpenGuideHotkey.getHotkey());

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> GuideClientCommand
                .register(dispatcher, GuideMEFabricClient::createFeedback));
        // These are meant for command blocks only usable in single player
        CommandRegistrationCallback.EVENT
                .register((dispatcher, registryAccess, environment) -> StructureCommands.register(dispatcher));

        ClientPlayNetworking.registerGlobalReceiver(OpenGuideRequest.TYPE,
                (payload, context) -> payload.handle(context.player()));

        ItemModels.ID_MAPPER.put(GuideItemDispatchUnbaked.ID, GuideItemDispatchUnbaked.CODEC);
        PictureInPictureRendererRegistry
                .register(context -> new ScenePictureInPictureRenderer(context.bufferSource()));
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(GuideReloadListener.ID,
                new GuideReloadListener());

        ClientTickEvents.START_CLIENT_TICK.register(minecraft -> client.tick());
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> OpenGuideHotkey.onClientTickEnd());

        ClientRecipeSynchronizedEvent.EVENT.register((minecraft, synced) -> {
            var types = new HashSet<RecipeType<?>>(GuideME.getSyncedRecipeTypes());
            for (var holder : synced.recipes()) {
                types.add(holder.value().getType());
            }
            client.onReceiveRecipes(RecipeMap.create(synced.recipes()), types);
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraft) -> client.onPlayerConnect());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> client.onPlayerDisconnect());

        SiteExportOnStartup.init();
        screenReplacer = GuideOnStartup.createScreenReplacer();
    }

    private static ExportFeedbackSink createFeedback(FabricClientCommandSource source) {
        return new ExportFeedbackSink() {
            @Override
            public void sendFeedback(Component message) {
                source.sendFeedback(message);
            }

            @Override
            public void sendError(Component message) {
                source.sendError(message);
            }
        };
    }

    /**
     * Called with every screen that is about to open.
     *
     * @return The screen to open instead.
     */
    @Nullable
    public static Screen replaceScreen(@Nullable Screen newScreen) {
        return newScreen != null && screenReplacer != null ? screenReplacer.apply(newScreen) : newScreen;
    }
}
