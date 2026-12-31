package guideme.internal.util;

import java.util.Objects;
import java.util.function.Supplier;
import org.jetbrains.annotations.Nullable;

/**
 * Asks for a value the first time it is needed, and keeps it until told to forget it.
 */
public final class Lazy<T> implements Supplier<T> {
    private final Supplier<? extends T> source;
    @Nullable
    private T value;

    private Lazy(Supplier<? extends T> source) {
        this.source = Objects.requireNonNull(source, "source");
    }

    public static <T> Lazy<T> of(Supplier<? extends T> source) {
        return new Lazy<>(source);
    }

    @Override
    public synchronized T get() {
        if (value == null) {
            value = Objects.requireNonNull(source.get(), "The source of a lazy value returned null");
        }
        return value;
    }

    /**
     * The next {@link #get()} asks the source again.
     */
    public synchronized void invalidate() {
        value = null;
    }
}
