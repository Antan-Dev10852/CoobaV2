package antan.cooba.platform;

import java.nio.file.Path;
import java.util.Optional;

public interface CoobaPlatform {
    String loaderName();

    Path configDirectory();

    boolean isModLoaded(String modId);

    Optional<String> modVersion(String modId);
}
