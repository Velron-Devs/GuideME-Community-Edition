package guideme.document.interaction;

import guideme.siteexport.ExportableResourceProvider;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

public interface GuideTooltip extends ExportableResourceProvider {

    default ItemStack getIcon() {
        return ItemStack.EMPTY;
    }

    List<ClientTooltipComponent> getLines();

    /**
     * @param maxWidth The width that is free beside the mouse, in pixels. Tooltips made of text should break lines that
     *                 are wider.
     */
    default List<ClientTooltipComponent> getLines(int maxWidth) {
        return getLines();
    }

}
