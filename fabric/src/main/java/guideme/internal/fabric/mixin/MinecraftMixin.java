package guideme.internal.fabric.mixin;

import guideme.internal.fabric.GuideMEFabricClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    @Nullable
    private Screen guideme$replaceScreen(@Nullable Screen screen) {
        return GuideMEFabricClient.replaceScreen(screen);
    }
}
