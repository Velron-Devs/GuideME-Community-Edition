package guideme.internal.fabric.platform;

import static org.assertj.core.api.Assertions.assertThat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.junit.jupiter.api.Test;

class GuiKeyMappingTest {
    private static final String CATEGORY = "key.categories.misc";

    @Test
    void leavesTheKeyToOthersWhenCreated() {
        var other = new KeyMapping("test.created.other", InputConstants.KEY_G, CATEGORY);
        new GuiKeyMapping("test.created.gui", InputConstants.KEY_G, CATEGORY);

        assertReceivesClicks(other, InputConstants.KEY_G);
    }

    @Test
    void leavesTheKeyToOthersWhenKeysAreReassigned() {
        var other = new KeyMapping("test.reset.other", InputConstants.KEY_H, CATEGORY);
        // Which of several mappings gets the key depends on their names, so one of these would
        for (int i = 0; i < 50; i++) {
            new GuiKeyMapping("test.reset.gui" + i, InputConstants.KEY_H, CATEGORY);
        }

        KeyMapping.resetMapping();

        assertReceivesClicks(other, InputConstants.KEY_H);
    }

    private static void assertReceivesClicks(KeyMapping mapping, int keyCode) {
        var key = InputConstants.Type.KEYSYM.getOrCreate(keyCode);
        KeyMapping.click(key);
        KeyMapping.set(key, true);

        assertThat(mapping.consumeClick()).isTrue();
        assertThat(mapping.isDown()).isTrue();
    }
}
