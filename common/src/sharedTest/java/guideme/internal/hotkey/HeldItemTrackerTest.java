package guideme.internal.hotkey;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class HeldItemTrackerTest {
    private final HeldItemTracker<String> tracker = new HeldItemTracker<>(3, Set.of("a", "b")::contains);

    private String tick(boolean keyHeld, String... tooltips) {
        for (var tooltip : tooltips) {
            tracker.onTooltip(tooltip);
        }
        return tracker.tick(keyHeld);
    }

    @Test
    void opensAfterHoldingTheKeyLongEnough() {
        assertThat(tick(true, "a")).isNull();
        assertThat(tick(true, "a")).isNull();
        assertThat(tracker.getProgress("a", 0)).isEqualTo(2 / 3f);
        assertThat(tick(true, "a")).isEqualTo("a");
        assertThat(tracker.getProgress("a", 0)).isZero();
    }

    @Test
    void doesNothingWithoutTheKeyOrAPage() {
        for (int i = 0; i < 10; i++) {
            assertThat(tick(false, "a")).isNull();
        }
        for (int i = 0; i < 10; i++) {
            assertThat(tick(true, "no_page")).isNull();
        }
    }

    @Test
    void tooltipsOfOtherItemsDoNotInterrupt() {
        assertThat(tick(true, "a")).isNull();
        assertThat(tick(true, "b", "no_page", "a")).isNull();
        assertThat(tick(true, "a", "b")).isEqualTo("a");
    }

    @Test
    void picksTheItemUnderTheCursorWhichIsDrawnLast() {
        tick(true, "b", "a");
        tick(true, "b", "a");
        assertThat(tick(true, "b", "a")).isEqualTo("a");
    }

    @Test
    void startsOverForAnotherItem() {
        tick(true, "a");
        tick(true, "a");
        assertThat(tick(true, "b")).isNull();
        assertThat(tracker.getProgress("a", 0)).isZero();
        assertThat(tracker.getProgress("b", 0)).isEqualTo(1 / 3f);
    }

    @Test
    void ticksWithoutAFrameAreIgnored() {
        tick(true, "a");
        assertThat(tick(true)).isNull();
        tick(true, "a");
        assertThat(tick(true)).isNull();
        assertThat(tick(true, "a")).isEqualTo("a");
    }
}
