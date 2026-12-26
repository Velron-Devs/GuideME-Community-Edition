package guideme.internal.fabric.mixin;

import guideme.internal.hotkey.OpenGuideHotkey;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric API's tooltip event doesn't say which player the tooltip is for, and there's none while the search of the
 * creative inventory is being built.
 */
@Mixin(ItemStack.class)
public class ItemStackMixin {
    // TAIL: not when the item hides its tooltip, which returns early
    @Inject(method = "getTooltipLines", at = @At("TAIL"))
    private void guideme$addGuideHotkey(Item.TooltipContext context, @Nullable Player player, TooltipFlag flag,
            CallbackInfoReturnable<List<Component>> cir) {
        OpenGuideHotkey.handleTooltip(player, (ItemStack) (Object) this, flag, cir.getReturnValue());
    }
}
