package guideme.internal.fabric;

import guideme.internal.GuideMEClient;
import guideme.internal.GuideOnStartup;
import guideme.internal.command.GuideClientCommand;
import guideme.internal.command.StructureCommands;
import guideme.internal.fabric.item.GuideItemModelPlugin;
import guideme.internal.hotkey.OpenGuideHotkey;
import guideme.internal.network.OpenGuideRequest;
import java.util.function.UnaryOperator;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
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

        KeyBindingHelper.registerKeyBinding(OpenGuideHotkey.getHotkey());

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> GuideClientCommand
                .register(dispatcher, FabricClientCommandSource::sendError));
        // These are meant for command blocks only usable in single player
        CommandRegistrationCallback.EVENT
                .register((dispatcher, registryAccess, environment) -> StructureCommands.register(dispatcher));

        ClientPlayNetworking.registerGlobalReceiver(OpenGuideRequest.TYPE,
                (payload, context) -> payload.handle(context.player()));

        ModelLoadingPlugin.register(new GuideItemModelPlugin());
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new FabricGuideReloadListener());

        ClientTickEvents.START_CLIENT_TICK.register(minecraft -> client.tick());
        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> OpenGuideHotkey.onClientTickEnd());

        screenReplacer = GuideOnStartup.createScreenReplacer();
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
