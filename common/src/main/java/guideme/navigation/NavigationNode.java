package guideme.navigation;

import guideme.internal.util.Lazy;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import org.jetbrains.annotations.Nullable;

public record NavigationNode(
        @Nullable Identifier pageId,
        String title,
        @Nullable @Deprecated(forRemoval = true) ItemStackTemplate icon,
        @Nullable Supplier<ItemStack> iconFactory,
        List<NavigationNode> children,
        int position,
        boolean hasPage,
        @Nullable Integer maxDepth) {
    public NavigationNode(@Nullable Identifier pageId,
            String title,
            @Nullable ItemStackTemplate icon,
            @Nullable Supplier<ItemStack> iconFactory,
            List<NavigationNode> children,
            int position,
            boolean hasPage) {
        this(pageId, title, icon, iconFactory, children, position, hasPage, null);
    }

    public NavigationNode(@Nullable Identifier pageId,
            String title,
            @Nullable ItemStackTemplate icon,
            List<NavigationNode> children,
            int position,
            boolean hasPage) {
        this(pageId, title, icon, icon != null ? Lazy.of(icon::create) : null, children, position, hasPage);
    }
}
