package guideme.internal.hotkey;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * Decides which item the guide is opened for while the key is held.
 * <p/>
 * Tooltips are not only made for the item under the cursor: other mods also make them for the items around it, i.e. to
 * color their slots. So all items of a tick are collected, and the one the key is held for only changes once it is no
 * longer among them.
 */
final class HeldItemTracker<T> {
    private final int ticksToOpen;
    private final Predicate<T> hasPage;
    // The items that tooltips were made for since the last tick, in order
    private final Set<T> shown = new LinkedHashSet<>();
    @Nullable
    private T current;
    // Full ticks since the button was held (reduces slowly when not held)
    private int ticksHeld;
    // Is the key to open currently held
    private boolean holding;

    HeldItemTracker(int ticksToOpen, Predicate<T> hasPage) {
        this.ticksToOpen = ticksToOpen;
        this.hasPage = hasPage;
    }

    void onTooltip(T item) {
        // The most recent one goes last
        shown.remove(item);
        shown.add(item);
    }

    /**
     * @return The item to open the guide for, if the key has just been held for long enough.
     */
    @Nullable
    T tick(boolean keyHeld) {
        // Below 20 frames per second, there are ticks without any tooltip
        if (shown.isEmpty()) {
            return null;
        }

        if (current == null || !shown.contains(current)) {
            current = null;
            ticksHeld = 0;
            // The tooltip of the item under the cursor is drawn after the slots
            for (var item : shown) {
                if (hasPage.test(item)) {
                    current = item;
                }
            }
        }
        shown.clear();

        holding = keyHeld && current != null;
        if (!holding) {
            ticksHeld = Math.max(0, ticksHeld - 2);
        } else if (++ticksHeld >= ticksToOpen) {
            // Reset immediately to avoid reopening another page if our cursor lands on an item
            var result = current;
            reset();
            return result;
        }
        return null;
    }

    void reset() {
        shown.clear();
        current = null;
        ticksHeld = 0;
        holding = false;
    }

    /**
     * @param partialTick How far into the current tick we are.
     * @return How much of the time needed to open the guide for the item has passed, from 0 to 1.
     */
    float getProgress(T item, float partialTick) {
        if (!Objects.equals(item, current)) {
            return 0;
        }
        var progress = (ticksHeld + (holding ? partialTick : -partialTick)) / ticksToOpen;
        return Math.clamp(progress, 0f, 1f);
    }
}
