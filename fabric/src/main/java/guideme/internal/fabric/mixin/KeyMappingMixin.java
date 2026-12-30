package guideme.internal.fabric.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.platform.InputConstants;
import guideme.internal.fabric.platform.GuiKeyMapping;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Minecraft gives each key to a single mapping, so one that only matters in screens could leave another mod's mapping
 * for the same key without it. NeoForge has contexts for this.
 */
@Mixin(KeyMapping.class)
public class KeyMappingMixin {
    // Also called for the map of all mappings by name, which has to keep every one
    @WrapWithCondition(method = {
            "<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V",
            "resetMapping" }, at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static boolean guideme$leaveKeyToOthers(Map<?, ?> map, Object key, Object mapping) {
        return !(key instanceof InputConstants.Key && mapping instanceof GuiKeyMapping);
    }
}
