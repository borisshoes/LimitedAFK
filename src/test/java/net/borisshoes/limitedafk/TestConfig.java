package net.borisshoes.limitedafk;

import net.borisshoes.borislib.config.ConfigManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Loads the mod's config the way {@link LimitedAFK#onInitialize()} does, but from a file the test writes. The config
 * is static and shared by every test, so a test that reads it loads the values it relies on first.
 */
public final class TestConfig {
   private TestConfig(){
   }

   public static ConfigManager load(Path file, String... lines) throws IOException{
      Files.write(file, List.of(lines));
      // An absolute file name resolves to itself, so the file stays in the test's temp dir instead of the config dir
      LimitedAFK.CONFIG = new ConfigManager(LimitedAFK.MOD_ID, "Limited AFK", file.toAbsolutePath().toString(), LimitedAFK.CONFIG_SETTINGS);
      return LimitedAFK.CONFIG;
   }
}
