package net.borisshoes.limitedafk;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

// Not in the mixins package, since Mixin refuses to load any other class from there
class MixinTargetsTest {
   // Each mixin and the class it targets. The server first loads either target when a player joins, so a dev server
   // that starts fine says nothing about them.
   private static final Map<String, String> TARGETS = Map.of(
         "PlayerListMixin", "net.minecraft.server.players.PlayerList",
         "ServerGamePacketListenerImplMixin", "net.minecraft.server.network.ServerGamePacketListenerImpl");

   @Test
   void everyMixinInTheConfigIsChecked() throws IOException{
      JsonObject config;
      try(Reader reader = new InputStreamReader(Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream("limitedafk.mixins.json")), StandardCharsets.UTF_8)){
         config = JsonParser.parseReader(reader).getAsJsonObject();
      }
      Set<String> mixins = new HashSet<>();
      for(JsonElement mixin : config.getAsJsonArray("mixins")){
         mixins.add(mixin.getAsString());
      }
      assertEquals(TARGETS.keySet(), mixins);
   }

   @Test
   void everyMixinAppliesToItsTarget() throws ClassNotFoundException{
      // Loading a target applies its mixins, and with defaultRequire = 1 an injection that no longer matches throws here
      for(Map.Entry<String, String> entry : TARGETS.entrySet()){
         Class<?> target = Class.forName(entry.getValue(), false, getClass().getClassLoader());
         // Mixin marks each handler it merges into the target with the mixin it came from
         String mixin = "net.borisshoes.limitedafk.mixins." + entry.getKey();
         boolean applied = Arrays.stream(target.getDeclaredMethods()).map(method -> method.getAnnotation(MixinMerged.class)).anyMatch(merged -> merged != null && merged.mixin().equals(mixin));
         assertTrue(applied, entry.getKey() + " was not applied to " + entry.getValue());
      }
   }
}
