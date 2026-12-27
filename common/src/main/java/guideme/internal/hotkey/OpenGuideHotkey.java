package guideme.internal.hotkey;

import com.google.common.base.Strings;
import com.mojang.blaze3d.platform.InputConstants;
import guideme.Guide;
import guideme.PageAnchor;
import guideme.indices.ItemIndex;
import guideme.internal.GuideMEClient;
import guideme.internal.GuideRegistry;
import guideme.internal.GuidebookText;
import guideme.internal.platform.ClientServices;
import guideme.internal.screen.GuideScreen;
import guideme.ui.GuideUiHost;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

/**
 * Adds a "Hold X to show guide" tooltip
 */
public final class OpenGuideHotkey {
    private static final KeyMapping OPEN_GUIDE_MAPPING = ClientServices.CLIENT.createGuiKeyMapping(
            "key.guideme.guide", InputConstants.KEY_G,
            "key.guideme.category");

    private static final int TICKS_TO_OPEN = 10;

    private static final HeldItemTracker<ResourceLocation> TRACKER = new HeldItemTracker<>(TICKS_TO_OPEN,
            itemId -> findPage(itemId) != null);

    private OpenGuideHotkey() {
    }

    private record FoundPage(Guide guide, PageAnchor page) {
    }

    /**
     * Called at the end of every client tick. This is also where the guide is opened, since tooltips are made while a
     * frame is being drawn, and changing the page releases textures that frame may still need.
     */
    public static void onClientTickEnd() {
        if (!isKeyBound()) {
            TRACKER.reset();
            return;
        }

        var itemId = TRACKER.tick(isKeyHeld());
        var foundPage = itemId != null ? findPage(itemId) : null;
        if (foundPage == null) {
            return;
        }

        var guide = foundPage.guide();
        if (Minecraft.getInstance().screen instanceof GuideUiHost uiHost && uiHost.getGuide() == guide) {
            uiHost.navigateTo(foundPage.page());
        } else {
            GuideMEClient.openGuideAtAnchor(guide, foundPage.page());
        }
    }

    /**
     * Called for every item tooltip that is about to be shown.
     *
     * @param viewer The player the tooltip is for, if any.
     */
    public static void handleTooltip(@Nullable Player viewer, ItemStack itemStack, TooltipFlag tooltipFlag,
            List<Component> lines) {
        // Ignore events fired for anything but the current local player,
        // for example while building the search tree for the creative menu
        if (viewer != Minecraft.getInstance().player) {
            return;
        }
        // Recipe viewers make tooltips on other threads for their search
        if (!Minecraft.getInstance().isSameThread()) {
            return;
        }
        // Player didn't bind the key
        if (!isKeyBound()) {
            return;
        }

        var itemId = itemStack.getItemHolder()
                .unwrapKey()
                .map(ResourceKey::location)
                .orElse(null);
        if (itemId == null) {
            return;
        }
        TRACKER.onTooltip(itemId);

        var foundPage = findPage(itemId);
        if (foundPage == null) {
            return;
        }

        var guide = foundPage.guide();
        var pageAnchor = foundPage.page();

        // Don't do anything if we're already on the target page
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof GuideScreen guideScreen
                && guideScreen.getGuide() == guide
                && guideScreen.getCurrentPageId().equals(pageAnchor.pageId())) {
            return;
        }

        var component = makeProgressBar(
                TRACKER.getProgress(itemId, minecraft.getTimer().getRealtimeDeltaTicks()));
        // It may happen that we're the only line
        if (lines.isEmpty()) {
            lines.add(component);
        } else {
            lines.add(1, component);
        }
    }

    private static Component makeProgressBar(float progress) {
        var minecraft = Minecraft.getInstance();

        var holdW = GuidebookText.HoldToShow
                .text(getHotkey().getTranslatedKeyMessage().copy().withStyle(ChatFormatting.GRAY))
                .withStyle(ChatFormatting.DARK_GRAY);

        var fontRenderer = minecraft.font;
        var charWidth = fontRenderer.width("|");
        var tipWidth = fontRenderer.width(holdW);

        var total = tipWidth / charWidth;
        var current = (int) (progress * total);

        if (progress > 0) {
            var result = Component.literal(Strings.repeat("|", current)).withStyle(ChatFormatting.GRAY);
            if (progress < 1)
                result = result.append(
                        Component.literal(Strings.repeat("|", total - current)).withStyle(ChatFormatting.DARK_GRAY));
            return result;
        }

        return holdW;
    }

    @Nullable
    private static FoundPage findPage(ResourceLocation itemId) {
        for (var guide : GuideRegistry.getAll()) {
            if (guide.isAvailableToOpenHotkey()) {
                var page = guide.getIndex(ItemIndex.class).get(itemId);
                if (page != null) {
                    return new FoundPage(guide, page);
                }
            }
        }
        return null;
    }

    /**
     * This circumvents any current UI key handling.
     */
    private static boolean isKeyHeld() {
        int keyCode = getHotkey().key.getValue();
        var window = Minecraft.getInstance().getWindow().getWindow();

        return InputConstants.isKeyDown(window, keyCode);
    }

    private static boolean isKeyBound() {
        return !OPEN_GUIDE_MAPPING.isUnbound();
    }

    public static KeyMapping getHotkey() {
        return OPEN_GUIDE_MAPPING;
    }
}
