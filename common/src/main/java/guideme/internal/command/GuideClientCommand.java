package guideme.internal.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import guideme.Guides;
import guideme.PageAnchor;
import guideme.internal.GuideMEClient;
import guideme.internal.GuideRegistry;
import guideme.internal.GuidebookText;
import guideme.internal.siteexport.ExportFeedbackSink;
import guideme.internal.siteexport.SiteExporter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class GuideClientCommand {
    private GuideClientCommand() {
    }

    /**
     * @param <S>      What each loader has as the source of a client command.
     * @param feedback Shows messages to whoever ran the command.
     */
    public static <S> void register(CommandDispatcher<S> dispatcher, Function<S, ExportFeedbackSink> feedback) {
        var rootCommand = LiteralArgumentBuilder.<S>literal("guidemec");

        rootCommand.then(
                RequiredArgumentBuilder.<S, Identifier>argument("guide", GuideIdArgument.argument())
                        .then(LiteralArgumentBuilder.<S>literal("export")
                                .executes(context -> {
                                    var guideId = GuideIdArgument.getGuide(context, "guide");
                                    var outputFolder = Minecraft.getInstance().gameDirectory.toPath()
                                            .resolve("guideme_exports").resolve(guideId.toDebugFileName());
                                    try {
                                        Files.createDirectories(outputFolder);
                                    } catch (IOException e) {
                                        feedback.apply(context.getSource()).sendError(Component
                                                .literal("Failed to create output folder for export: " + outputFolder));
                                        return 1;
                                    }

                                    var guide = GuideRegistry.getById(guideId);
                                    if (guide == null) {
                                        feedback.apply(context.getSource())
                                                .sendError(Component.literal("Couldn't find guide " + guideId));
                                        return 1;
                                    }

                                    new SiteExporter(Minecraft.getInstance(), outputFolder, guide)
                                            .export(feedback.apply(context.getSource()));
                                    return 0;
                                }))
                        .then(LiteralArgumentBuilder.<S>literal("open")
                                .executes(context -> {
                                    var guideId = GuideIdArgument.getGuide(context, "guide");
                                    var guide = Guides.getById(guideId);
                                    if (guide == null) {
                                        feedback.apply(context.getSource())
                                                .sendError(GuidebookText.ItemInvalidGuideId.text(guideId.toString()));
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
        Minecraft.getInstance().schedule(openGuide);
    }
}
