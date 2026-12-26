package guideme.internal.platform;

import guideme.internal.platform.services.IPlatformHelper;
import java.util.ServiceLoader;

/**
 * Finds what each loader does its own way. Every loader module lists its implementations in
 * {@code META-INF/services/<interface name>}.
 */
public final class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    private Services() {
    }

    static <T> T load(Class<T> serviceClass) {
        // This class's loader, not the thread's: the mod's classes may not be visible from the thread that first
        // touches this class.
        return ServiceLoader.load(serviceClass, Services.class.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No service found for " + serviceClass.getName()));
    }
}
