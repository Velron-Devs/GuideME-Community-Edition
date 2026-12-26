package guideme.internal.platform;

import guideme.internal.platform.services.IClientPlatformHelper;

/**
 * The same as {@link Services}, for what only exists on the client. Never use it from code that a dedicated server
 * runs.
 */
public final class ClientServices {
    public static final IClientPlatformHelper CLIENT = Services.load(IClientPlatformHelper.class);

    private ClientServices() {
    }
}
