package net.borisshoes.limitedafk;

import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PlayerDataTest {
   // The actions that count towards activity, under the names the mixins and callbacks record them as
   private static final String[] ACTIONS = {"playerLook", "playerMove", "playerInteract", "playerAction", "selectSlot", "chatMessage"};
   private static final long NOW = 1_700_000_000_000L;

   @TempDir
   Path tempDir;

   @BeforeAll
   static void bootstrap(){
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
   }

   @BeforeEach
   void loadDefaultConfig() throws IOException{
      TestConfig.load(configFile());
   }

   private Path configFile(){
      return tempDir.resolve("LimitedAFK.properties");
   }

   private static long afkTimer(){
      return 1000L * LimitedAFK.CONFIG.getInt(LimitedAFK.AFK_TIMER);
   }

   private static PlayerData didAt(LimitedAFK.AFKLevel level, long time, String... actions){
      PlayerData data = new PlayerData(UUID.randomUUID());
      data.setAfkLevel(level);
      for(String action : actions){
         data.updateActionTime(action, time);
      }
      return data;
   }

   // The check update makes every second, minus the creative and spectator exemption
   private static boolean isAfkAt(PlayerData data, long time){
      return data.getAfkCount(time, afkTimer()) < data.getAfkThreshold();
   }

   private static PlayerData withTimes(long totalTime, long afkTime){
      PlayerData data = new PlayerData(UUID.randomUUID());
      data.copyFromOldData(totalTime, totalTime - afkTime, afkTime, 0L, 0L, 0L, 0L, true, false, null, new HashMap<>());
      return data;
   }

   private static CompoundTag save(PlayerData data){
      CompoundTag tag = new CompoundTag();
      data.writeNbt(tag);
      return tag;
   }

   private static PlayerData load(CompoundTag tag){
      PlayerData data = new PlayerData(UUID.randomUUID());
      data.read(TagValueInput.create(ProblemReporter.DISCARDING, RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), tag));
      return data;
   }

   @Test
   void doingEverythingKeepsAPlayerActiveAtEveryLevel(){
      for(LimitedAFK.AFKLevel level : LimitedAFK.AFKLevel.values()){
         assertFalse(isAfkAt(didAt(level, NOW, ACTIONS), NOW), level.name());
      }
   }

   @Test
   void actionsStopCountingOnceTheAfkTimerHasPassed(){
      PlayerData data = didAt(LimitedAFK.AFKLevel.LOW, NOW, ACTIONS);
      assertFalse(isAfkAt(data, NOW + afkTimer() - 1));
      assertTrue(isAfkAt(data, NOW + afkTimer()));
   }

   @Test
   void lookingAroundIsNeededToStayActive(){
      // Every other action together still falls short at every level
      for(LimitedAFK.AFKLevel level : LimitedAFK.AFKLevel.values()){
         assertTrue(isAfkAt(didAt(level, NOW, "playerMove", "playerInteract", "playerAction", "selectSlot", "chatMessage"), NOW), level.name());
      }
   }

   @Test
   void lookingMovingAndSwitchingSlotsIsEnoughAtEveryLevel(){
      for(LimitedAFK.AFKLevel level : LimitedAFK.AFKLevel.values()){
         assertFalse(isAfkAt(didAt(level, NOW, "playerLook", "playerMove", "selectSlot"), NOW), level.name());
      }
   }

   @Test
   void lowLevelIsMoreLenientThanMediumAndHigh(){
      String[] actions = {"playerLook", "playerMove", "playerInteract"};
      assertFalse(isAfkAt(didAt(LimitedAFK.AFKLevel.LOW, NOW, actions), NOW));
      assertTrue(isAfkAt(didAt(LimitedAFK.AFKLevel.MEDIUM, NOW, actions), NOW));
      assertTrue(isAfkAt(didAt(LimitedAFK.AFKLevel.HIGH, NOW, actions), NOW));
      assertTrue(isAfkAt(didAt(LimitedAFK.AFKLevel.LOW, NOW, "playerLook", "playerMove"), NOW));
   }

   @Test
   void failingACaptchaMakesARecentlyActivePlayerAfk(){
      PlayerData data = didAt(LimitedAFK.AFKLevel.HIGH, System.currentTimeMillis(), ACTIONS);
      data.captchaFail();
      assertTrue(isAfkAt(data, System.currentTimeMillis()));
   }

   @Test
   void failingACaptchaOnlyMovesRecentActionsBack(){
      // Older actions keep their time and actions never done are not made up, so /playtime actions stays truthful
      PlayerData data = new PlayerData(UUID.randomUUID());
      data.updateActionTime("playerLook", 1000L);
      data.captchaFail();
      assertEquals(1000L, data.getLastActionTime("playerLook"));
      assertEquals(Set.of("playerLook"), data.getLastActionTimes().keySet());
   }

   @Test
   void passingACaptchaCountsAsEveryActionJustDone(){
      PlayerData data = new PlayerData(UUID.randomUUID());
      long before = System.currentTimeMillis();
      data.captchaSuccess();
      long after = System.currentTimeMillis();
      for(String action : ACTIONS){
         long time = data.getLastActionTime(action);
         assertTrue(time >= before && time <= after, action);
      }
   }

   @Test
   void kicksOnceTheAfkShareReachesTheAllowedPercentage(){
      // The default allows 50%, and the share is rounded down to a whole percent first
      assertFalse(withTimes(10_000L, 4_999L).isOverAfkLimit());
      assertTrue(withTimes(10_000L, 5_000L).isOverAfkLimit());
   }

   @Test
   void allowedPercentageComesFromTheConfig() throws IOException{
      TestConfig.load(configFile(), "allowedAfkPercentage = 10");
      assertFalse(withTimes(10_000L, 999L).isOverAfkLimit());
      assertTrue(withTimes(10_000L, 1_000L).isOverAfkLimit());
   }

   @Test
   void neverKicksWhenDisabled() throws IOException{
      TestConfig.load(configFile(), "enabled = false");
      assertFalse(withTimes(10_000L, 10_000L).isOverAfkLimit());
   }

   @Test
   void playersFollowTheDefaultLevelUntilOneIsSetForThem() throws IOException{
      TestConfig.load(configFile(), "defaultAfkDetectionLevel = MEDIUM");
      PlayerData data = new PlayerData(UUID.randomUUID());
      assertEquals(LimitedAFK.AFKLevel.MEDIUM, data.getAfkLevel());
      data.setAfkLevel(LimitedAFK.AFKLevel.HIGH);
      assertEquals(LimitedAFK.AFKLevel.HIGH, data.getAfkLevel());
      data.resetLevel();
      assertEquals(LimitedAFK.AFKLevel.MEDIUM, data.getAfkLevel());
   }

   @Test
   void savedDataLoadsBackTheSame(){
      PlayerData data = withTimes(90_000L, 30_000L);
      data.updateActionTime("playerLook", NOW);
      data.updateActionTime("chatMessage", NOW - 5_000L);
      data.setAfkLevel(LimitedAFK.AFKLevel.HIGH);
      CompoundTag saved = save(data);
      saved.putString("username", "Steve"); // Only a joining player sets the name

      PlayerData loaded = load(saved);
      assertEquals(saved, save(loaded));
      assertEquals("Steve", loaded.getUsername());
      assertEquals(90_000L, loaded.getTotalTime());
      assertEquals(60_000L, loaded.getActiveTime());
      assertEquals(30_000L, loaded.getAfkTime());
      assertTrue(loaded.isAfk());
      assertEquals(NOW - 5_000L, loaded.getLastActionTime("chatMessage"));
      assertEquals(LimitedAFK.AFKLevel.HIGH, loaded.getAfkLevel());
   }

   @Test
   void savedMovesAndLooksLoadBack(){
      // Data files hold them as {x,y,z} and {x,y} compounds; they only fill while a player is online, so they are put
      // into the saved form here
      PlayerData data = new PlayerData(UUID.randomUUID());
      data.setAfkLevel(LimitedAFK.AFKLevel.HIGH);
      CompoundTag saved = save(data);
      ListTag moves = new ListTag();
      for(int i = 0; i < 3; i++){
         CompoundTag move = new CompoundTag();
         move.putDouble("x", 10.5 + i);
         move.putDouble("y", 64.0);
         move.putDouble("z", -3.25 * i);
         moves.add(move);
      }
      saved.put("moves", moves);
      ListTag looks = new ListTag();
      for(int i = 0; i < 2; i++){
         CompoundTag look = new CompoundTag();
         look.putFloat("x", 12.5f * i);
         look.putFloat("y", -90.0f + i);
         looks.add(look);
      }
      saved.put("looks", looks);

      CompoundTag resaved = save(load(saved));
      assertEquals(saved, resaved);
      assertEquals(saved, save(load(resaved)));
   }

   @Test
   void loadedPlayersWithoutALevelKeepFollowingTheDefault() throws IOException{
      PlayerData loaded = load(save(new PlayerData(UUID.randomUUID())));
      TestConfig.load(configFile(), "defaultAfkDetectionLevel = HIGH");
      assertEquals(LimitedAFK.AFKLevel.HIGH, loaded.getAfkLevel());
   }

   @Test
   void longestPlaytimeComesFirst(){
      // The order of /playtime all
      List<PlayerData> profiles = new ArrayList<>(List.of(withTimes(20L, 0L), withTimes(30L, 0L), withTimes(10L, 0L)));
      Collections.sort(profiles);
      assertEquals(List.of(30L, 20L, 10L), profiles.stream().map(PlayerData::getTotalTime).toList());
   }

   @Test
   void freshProfileHasNoAfkShare(){
      // No playtime yet must not divide by zero
      assertEquals(0.0, new PlayerData(UUID.randomUUID()).getPlaytimePercentage());
   }
}
