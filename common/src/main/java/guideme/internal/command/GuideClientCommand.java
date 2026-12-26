package guideme.internal.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.internal.GuideMEClient;
import guideme.internal.GuidebookText;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class GuideClientCommand {
    private GuideClientCommand() {
    }

    /**
     * @param <S>         What each loader has as the source of a client command.
     * @param sendFailure Shows an error to whoever ran the command.
     */
    public static <S> void register(CommandDispatcher<S> dispatcher, BiConsumer<S, Component> sendFailure) {
        var rootCommand = LiteralArgumentBuilder.<S>literal("guidemec");

        rootCommand.then(
                RequiredArgumentBuilder.<S, ResourceLocation>argument("guide", GuideIdArgument.argument())
                        .then(LiteralArgumentBuilder.<S>literal("export")
                                .executes(context -> {
                                    var guide = GuideIdArgument.getGuide(context, "guide");
                                    // Do we have a registered site exporter for the guide?
                                    // TODO
                                    return 0;
                                }))
                        .then(LiteralArgumentBuilder.<S>literal("open")
                                .executes(context -> {
                                    var guideId = GuideIdArgument.getGuide(context, "guide");
                                    var guide = Guides.getById(guideId);
                                    if (guide == null) {
                                        sendFailure.accept(context.getSource(),
                                                GuidebookText.ItemInvalidGuideId.text(guideId.toString()));
                                        return 1;
                                    }

                                    openLater(() -> GuideMEClient.openGuideAtPreviousPage(guide, guide.getStartPage()));
                                    return 0;
                                })
                                .then(
                                        RequiredArgumentBuilder
                                                .<S, PageAnchor>argument("page", PageAnchorArgument.argument())
                                                .executes(context -> {
                                                    var guideId = GuideIdArgument.getGuide(context, "guide");
                                                    var guide = Guides.getById(guideId);
                                                    var anchor = PageAnchorArgument.getPageAnchor(context, "page");
                                                    openLater(() -> GuideMEClient.openGuideAtAnchor(guide, anchor));
                                                    return 0;
                                                }))

                        ));

        dispatcher.register(rootCommand);
    }

    /**
     * Minecraft closes the screen after running a command from the chat, and with it a guide opened right away.
     */
    private static void openLater(Runnable openGuide) {
        Minecraft.getInstance().tell(openGuide);
    }
}
