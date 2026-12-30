package guideme.internal.fabric.platform;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/**
 * A key that is only used while a screen is open. It never receives clicks, nor counts as held, in the world: whoever
 * uses it has to ask for the state of the key itself.
 *
 * @see guideme.internal.fabric.mixin.KeyMappingMixin
 */
public class GuiKeyMapping extends KeyMapping {
    public GuiKeyMapping(String name, int keyCode, String category) {
        super(name, InputConstants.Type.KEYSYM, keyCode, category);
    }
}
