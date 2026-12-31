package guideme.document.interaction;

import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;

final class TooltipText {
    private TooltipText() {
    }

    /**
     * Breaks the lines that are wider than the given width.
     */
    static List<ClientTooltipComponent> wrap(List<Component> lines, int maxWidth) {
        var font = Minecraft.getInstance().font;
        return lines.stream()
                .flatMap(line -> font.width(line) <= maxWidth
                        ? Stream.of(line.getVisualOrderText())
                        : font.split(line, maxWidth).stream())
                .map(ClientTooltipComponent::create)
                .toList();
    }
}
