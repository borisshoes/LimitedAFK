package net.borisshoes.limitedafk.callbacks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import net.borisshoes.limitedafk.LimitedAFK;
import net.borisshoes.limitedafk.TestConfig;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.permissions.PermissionLevel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class CommandTreeTest {

   @TempDir
   Path tempDir;

   // Allows everything and remembers which permission nodes were checked
   private static class RecordingOwner implements PermissionContextOwner {
      private final Map<Identifier, PermissionLevel> checked = new HashMap<>();

      @Override
      public boolean checkPermission(Identifier permission, PermissionLevel defaultPermissionLevel){
         checked.put(permission, defaultPermissionLevel);
         return true;
      }
   }

   @BeforeAll
   static void bootstrap(){
      SharedConstants.tryDetectVersion();
      Bootstrap.bootStrap();
   }

   private CommandDispatcher<CommandSourceStack> registered() throws IOException{
      // The config command is generated from the config, which onInitialize loads before commands are registered
      TestConfig.load(tempDir.resolve("LimitedAFK.properties"));
      CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
      CommandRegisterCallback.registerCommands(dispatcher, Commands.createValidationContext(), Commands.CommandSelection.DEDICATED);
      return dispatcher;
   }

   @SuppressWarnings("unchecked")
   private static Map<Identifier, PermissionLevel> permissionsChecked(CommandDispatcher<CommandSourceStack> dispatcher, String... path){
      CommandNode<CommandSourceStack> node = dispatcher.findNode(List.of(path));
      assertNotNull(node, String.join(" ", path));
      RecordingOwner owner = new RecordingOwner();
      // Fabric's permission predicates take any permission owner, not only a command source
      assertTrue(((Predicate<Object>) (Predicate<?>) node.getRequirement()).test(owner));
      return owner.checked;
   }

   private static Identifier node(String path){
      return Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, path);
   }

   @Test
   void registersEveryCommand() throws IOException{
      Set<String> commands = registered().getRoot().getChildren().stream().map(CommandNode::getName).collect(Collectors.toSet());
      assertEquals(Set.of("afklist", "playtime", "afklevel", "limitedafk"), commands);
   }

   @Test
   void commandTreeConvertsLikeAtServerStartup() throws IOException{
      // The Commands constructor runs both conversions when the server starts, and they throw for Brigadier argument
      // types, plain requirement lambdas and suggestion providers that cannot be serialized
      CommandDispatcher<CommandSourceStack> dispatcher = registered();
      assertDoesNotThrow(() -> SuggestionBox.fromFullTree(dispatcher));
      assertDoesNotThrow(() -> ParseBox.fromFullTree(dispatcher));
   }

   @Test
   void permissionNodesKeepTheirNames() throws IOException{
      // LuckPerms maps limitedafk:playtime.others back to limitedafk.playtime.others, so existing grants keep working
      CommandDispatcher<CommandSourceStack> dispatcher = registered();
      assertEquals(Map.of(node("afklist"), PermissionLevel.ALL), permissionsChecked(dispatcher, "afklist"));
      assertEquals(Map.of(node("playtime"), PermissionLevel.ALL), permissionsChecked(dispatcher, "playtime"));
      assertEquals(Map.of(node("playtime.others"), PermissionLevel.GAMEMASTERS), permissionsChecked(dispatcher, "playtime", "player"));
      assertEquals(Map.of(node("playtime.all"), PermissionLevel.GAMEMASTERS), permissionsChecked(dispatcher, "playtime", "all"));
      assertEquals(Map.of(node("playtime.actions"), PermissionLevel.GAMEMASTERS), permissionsChecked(dispatcher, "playtime", "actions"));
      assertEquals(Map.of(), permissionsChecked(dispatcher, "afklevel"));
      assertEquals(Map.of(node("afklevel.set"), PermissionLevel.GAMEMASTERS), permissionsChecked(dispatcher, "afklevel", "set"));
      assertEquals(Map.of(node("afklevel.get"), PermissionLevel.GAMEMASTERS), permissionsChecked(dispatcher, "afklevel", "get"));
      assertEquals(Map.of(node("afklevel.reset"), PermissionLevel.GAMEMASTERS), permissionsChecked(dispatcher, "afklevel", "reset"));
      assertEquals(Map.of(node("config"), PermissionLevel.GAMEMASTERS), permissionsChecked(dispatcher, "limitedafk"));
   }

   @Test
   void playtimeRunsTheLiteralForABareNameAndLooksUpAQuotedOne() throws IOException{
      // A player named "all" is looked up with /playtime "all", while /playtime all still lists everyone
      CommandNode<CommandSourceStack> playtime = registered().getRoot().getChild("playtime");
      CommandNode<CommandSourceStack> player = playtime.getChild("player");
      assertEquals(List.of(playtime.getChild("all")), List.copyOf(playtime.getRelevantNodes(new StringReader("all"))));
      assertEquals(List.of(playtime.getChild("actions")), List.copyOf(playtime.getRelevantNodes(new StringReader("actions Steve"))));
      assertEquals(List.of(player), List.copyOf(playtime.getRelevantNodes(new StringReader("\"all\""))));
      assertEquals(List.of(player), List.copyOf(playtime.getRelevantNodes(new StringReader("Steve"))));
   }

   @Test
   void playtimePlayerArgumentReadsQuotedAndBareNames() throws CommandSyntaxException, IOException{
      ArgumentType<?> type = ((ArgumentCommandNode<?, ?>) registered().findNode(List.of("playtime", "player"))).getType();
      assertEquals("all", type.parse(new StringReader("\"all\"")));
      assertEquals("Steve_2", type.parse(new StringReader("Steve_2")));
      assertEquals("all", StringArgument.string().parse(new StringReader("\"all\"")));
   }

   private static List<String> suggestions(String typed, String... names){
      SuggestionsBuilder builder = new SuggestionsBuilder("playtime " + typed, "playtime ".length());
      Suggestions suggestions = CommandRegisterCallback.suggestPlayerNames(List.of(names), Set.of("all", "actions"), builder).join();
      return suggestions.getList().stream().map(Suggestion::getText).sorted().toList();
   }

   @Test
   void playtimeSuggestsNamesThatEqualALiteralInQuotes(){
      assertEquals(List.of("\"actions\"", "\"all\"", "Alex", "All"), suggestions("", "all", "actions", "Alex", "All"));
      assertEquals(List.of("\"all\"", "Alex", "All"), suggestions("al", "all", "actions", "Alex", "All", "Steve"));
   }

   @Test
   void playtimeSuggestionsSkipATypedQuote(){
      assertEquals(List.of("\"Alex\"", "\"all\""), suggestions("\"al", "all", "Alex", "Steve"));
      assertEquals(List.of("\"Steve\""), suggestions("\"", "Steve"));
   }
}
