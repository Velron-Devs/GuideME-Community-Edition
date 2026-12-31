package guideme.internal.neoforge;

import guideme.internal.GuideME;
import guideme.internal.GuideMEClient;
import guideme.internal.GuideOnStartup;
import guideme.internal.GuideReloadListener;
import guideme.internal.command.GuideClientCommand;
import guideme.internal.command.StructureCommands;
import guideme.internal.hotkey.OpenGuideHotkey;
import guideme.internal.item.GuideItemDispatchUnbaked;
import guideme.internal.neoforge.data.GuideMEModelProvider;
import guideme.internal.neoforge.data.localization.GuideMELanguageProvider;
import guideme.internal.neoforge.data.localization.languages.SpanishLanguageProvider;
import guideme.internal.scene.ScenePictureInPictureRenderer;
import guideme.internal.siteexport.ExportFeedbackSink;
import guideme.internal.siteexport.SiteExportOnStartup;
import guideme.internal.siteexport.TextureDownloader;
import guideme.internal.util.Blitter;
import guideme.render.GuiAssets;
import guideme.scene.annotation.InWorldAnnotationRenderer;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(value = GuideME.MOD_ID, dist = Dist.CLIENT)
public class GuideMENeoForgeClient {
    public GuideMENeoForgeClient(ModContainer modContainer, IEventBus modBus) {
        var clientConfig = new NeoForgeClientConfig();
        var client = new GuideMEClient(clientConfig);

        modContainer.registerConfig(ModConfig.Type.CLIENT, clientConfig.spec, "guideme.toml");

        modBus.addListener(RegisterEvent.class, e -> {
            if (e.getRegistryKey() == Registries.SOUND_EVENT) {
                Registry.register(BuiltInRegistries.SOUND_EVENT, GuideMEClient.GUIDE_CLICK_ID,
                        GuideMEClient.GUIDE_CLICK_EVENT);
            }
        });
        modBus.addListener(this::gatherData);
        modBus.addListener(this::registerHotkeys);

        NeoForge.EVENT_BUS.addListener(this::registerClientCommands);
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        modBus.addListener(this::resetSprites);

        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent evt) -> OpenGuideHotkey.handleTooltip(
                evt.getEntity(), evt.getItemStack(), evt.getFlags(), evt.getToolTip()));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post evt) -> OpenGuideHotkey.onClientTickEnd());

        modBus.addListener(this::registerItemModel);
        modBus.addListener(this::registerRenderPipelines);
        modBus.addListener(this::registerPipRenderers);

        modBus.addListener((AddClientReloadListenersEvent evt) -> evt.addListener(GuideReloadListener.ID,
                new GuideReloadListener()));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre evt) -> client.tick());

        NeoForge.EVENT_BUS.addListener(
                (RecipesReceivedEvent e) -> client.onReceiveRecipes(e.getRecipeMap(), e.getRecipeTypes()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> client.onPlayerConnect());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> client.onPlayerDisconnect());

        var screenReplacer = GuideOnStartup.createScreenReplacer();
        if (screenReplacer != null) {
            NeoForge.EVENT_BUS.addListener((ScreenEvent.Opening e) -> {
                var newScreen = screenReplacer.apply(e.getNewScreen());
                if (newScreen != e.getNewScreen()) {
                    e.setNewScreen(newScreen);
                }
            });
        }

        SiteExportOnStartup.init();

        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    private void resetSprites(TextureAtlasStitchedEvent event) {
        if (event.getAtlas().location().equals(AtlasIds.GUI)) {
            GuiAssets.resetSprites();
        }
    }

    private void registerItemModel(RegisterItemModelsEvent event) {
        event.register(GuideItemDispatchUnbaked.ID, GuideItemDispatchUnbaked.CODEC);
    }

    private void registerRenderPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(Blitter.GUI_TEXTURED_OPAQUE);
        event.registerPipeline(TextureDownloader.COPY_BLIT);
        event.registerPipeline(InWorldAnnotationRenderer.OCCLUDED_PIPELINE);
    }

    private void registerPipRenderers(RegisterPictureInPictureRenderersEvent event) {
        event.register(ScenePictureInPictureRenderer.State.class, ScenePictureInPictureRenderer::new);
    }

    private void registerHotkeys(RegisterKeyMappingsEvent e) {
        e.registerCategory(GuideMEClient.KEYBIND_CATEGORY);
        e.register(OpenGuideHotkey.getHotkey());
    }

    private void registerClientCommands(RegisterClientCommandsEvent evt) {
        GuideClientCommand.register(evt.getDispatcher(), source -> new ExportFeedbackSink() {
            @Override
            public void sendFeedback(Component message) {
                source.sendSystemMessage(message);
            }

            @Override
            public void sendError(Component message) {
                source.sendFailure(message);
            }
        });
    }

    // These are meant for command blocks only usable in single player
    private void registerCommands(RegisterCommandsEvent event) {
        StructureCommands.register(event.getDispatcher());
    }

    private void gatherData(GatherDataEvent.Client event) {
        var gen = event.getGenerator();
        var packOutput = gen.getPackOutput();
        gen.addProvider(true, new GuideMELanguageProvider(packOutput));
        gen.addProvider(true, new SpanishLanguageProvider(packOutput, SpanishLanguageProvider.SPAIN));
        gen.addProvider(true, new SpanishLanguageProvider(packOutput, SpanishLanguageProvider.MEXICO));
        gen.addProvider(true, new GuideMEModelProvider(packOutput));
    }

    /**
     * Returns a future that resolves when the client finished starting up.
     */
    public static CompletableFuture<Minecraft> afterClientStart(IEventBus modEventBus) {
        var future = new CompletableFuture<Minecraft>();

        modEventBus.addListener((FMLClientSetupEvent evt) -> {
            var client = Minecraft.getInstance();
            CompletableFuture<?> reload;

            if (client.getOverlay() instanceof LoadingOverlay loadingOverlay) {
                reload = loadingOverlay.reload.done();
            } else {
                reload = CompletableFuture.completedFuture(null);
            }

            reload.whenCompleteAsync((o, throwable) -> {
                if (throwable != null) {
                    future.completeExceptionally(throwable);
                } else {
                    future.complete(client);
                }
            }, client);
        });

        return future;
    }
}
