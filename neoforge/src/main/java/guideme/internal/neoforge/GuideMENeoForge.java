package guideme.internal.neoforge;

import guideme.internal.GuideME;
import guideme.internal.command.GuideCommand;
import guideme.internal.command.GuideIdArgument;
import guideme.internal.command.PageAnchorArgument;
import guideme.internal.item.GuideItem;
import guideme.internal.network.OpenGuideRequest;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(value = GuideME.MOD_ID)
public class GuideMENeoForge {
    private static final DeferredRegister.Items DR_ITEMS = DeferredRegister.createItems(GuideME.MOD_ID);
    private static final DeferredRegister<ArgumentTypeInfo<?, ?>> DR_ARGUMENT_TYPE_INFOS = DeferredRegister
            .create(Registries.COMMAND_ARGUMENT_TYPE, GuideME.MOD_ID);

    public GuideMENeoForge(IEventBus modBus) {
        DR_ITEMS.registerItem(GuideItem.ID.getPath(), GuideItem::new);

        DR_ARGUMENT_TYPE_INFOS.register("guide_id", () -> ArgumentTypeInfos.registerByClass(GuideIdArgument.class,
                SingletonArgumentInfo.contextFree(GuideIdArgument::argument)));
        DR_ARGUMENT_TYPE_INFOS.register("page_anchor", () -> ArgumentTypeInfos.registerByClass(PageAnchorArgument.class,
                SingletonArgumentInfo.contextFree(PageAnchorArgument::argument)));

        var drDataComponents = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, GuideME.MOD_ID);
        drDataComponents.register("guide_id", () -> GuideME.GUIDE_ID_COMPONENT);

        DR_ARGUMENT_TYPE_INFOS.register(modBus);
        DR_ITEMS.register(modBus);
        drDataComponents.register(modBus);

        modBus.addListener(this::registerNetworking);

        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener(this::sendRecipes);
    }

    private void registerCommands(RegisterCommandsEvent event) {
        GuideCommand.register(event.getDispatcher());
    }

    /**
     * Clients no longer get the recipes unless a mod asks for them.
     */
    private void sendRecipes(OnDatapackSyncEvent event) {
        event.sendRecipes(GuideME.getSyncedRecipeTypes());
    }

    private void registerNetworking(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1.0");
        registrar.playToClient(OpenGuideRequest.TYPE, OpenGuideRequest.STREAM_CODEC,
                (payload, context) -> payload.handle(context.player()));
    }
}
