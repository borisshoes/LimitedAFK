package net.borisshoes.limitedafk;

import net.borisshoes.borislib.config.ConfigManager;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LimitedAFKTest {

   @TempDir
   Path tempDir;

   @BeforeAll
   static void bootstrap(){
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
   }

   private ConfigManager load(String... lines) throws IOException{
      return TestConfig.load(tempDir.resolve("LimitedAFK.properties"), lines);
   }

   // Whatever language the test runs with, the units come from the same keys
   private static String unit(String name){
      return Component.translatable("text.limitedafk." + name).getString();
   }

   @Test
   void configValuesOutsideTheirLimitsAreClamped() throws IOException{
      ConfigManager config = load("allowedAfkPercentage = 150", "afkTimer = 5", "captchaTimer = 30");
      assertEquals(100, config.getInt(LimitedAFK.ALLOWED_AFK_PERCENTAGE));
      assertEquals(60, config.getInt(LimitedAFK.AFK_TIMER));
      assertEquals(120, config.getInt(LimitedAFK.CAPTCHA_TIMER));
      assertEquals(0, load("allowedAfkPercentage = -5").getInt(LimitedAFK.ALLOWED_AFK_PERCENTAGE));
   }

   @Test
   void timeIsWrittenInDaysHoursMinutesAndSeconds(){
      long millis = ((2 * 24 + 3) * 3600 + 4 * 60 + 5) * 1000L;
      assertEquals("2 " + unit("days") + " 3 " + unit("hours") + " 4 " + unit("minutes") + " 5 " + unit("seconds"), LimitedAFK.timeToStr(millis).getString());
   }

   @Test
   void unitsThatAreZeroAreLeftOut(){
      assertEquals("1 " + unit("hours") + " 30 " + unit("seconds"), LimitedAFK.timeToStr((3600 + 30) * 1000L).getString());
      assertEquals("2 " + unit("days"), LimitedAFK.timeToStr(2 * 86_400_000L).getString());
   }

   @Test
   void lessThanASecondIsShownAsZeroSeconds(){
      assertEquals("0 " + unit("seconds"), LimitedAFK.timeToStr(0).getString());
      assertEquals("0 " + unit("seconds"), LimitedAFK.timeToStr(999).getString());
   }
}
