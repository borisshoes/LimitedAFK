package net.borisshoes.limitedafk.callbacks;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.borisshoes.borislib.config.values.EnumConfigValue;
import net.borisshoes.limitedafk.LimitedAFK;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionLevel;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.commands.arguments.EntityArgument.getPlayer;
import static net.minecraft.commands.arguments.EntityArgument.player;
import static net.minecraft.commands.arguments.StringArgument.*;

public class CommandRegisterCallback {
   
   public static CompletableFuture<Suggestions> getPlayerSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder){
      String start = builder.getRemaining().toLowerCase(Locale.ROOT);
      Set<String> items = new HashSet<>(context.getSource().onlinePlayerNames());
      items.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(start)).forEach(builder::suggest);
      return builder.buildFuture();
   }
   
   // Brigadier picks an exact literal over the player argument, so players named after one of these are looked up in quotes
   private static final Set<String> PLAYTIME_LITERALS = Set.of("all", "actions");
   
   public static CompletableFuture<Suggestions> getPlaytimePlayerSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder){
      return suggestPlayerNames(context.getSource().onlinePlayerNames(), PLAYTIME_LITERALS, builder);
   }
   
   // Suggests the names that start with what was typed, in quotes if a quote was typed or the name equals a literal
   static CompletableFuture<Suggestions> suggestPlayerNames(Collection<String> names, Set<String> literals, SuggestionsBuilder builder){
      String remaining = builder.getRemaining();
      boolean quoted = remaining.startsWith("\"");
      String start = (quoted ? remaining.substring(1) : remaining).toLowerCase(Locale.ROOT);
      for(String name : new HashSet<>(names)){
         if(name.toLowerCase(Locale.ROOT).startsWith(start)){
            builder.suggest(quoted || literals.contains(name) ? "\"" + name + "\"" : name);
         }
      }
      return builder.buildFuture();
   }
   
   public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandRegistryAccess, Commands.CommandSelection registrationEnvironment){
      
      dispatcher.register(literal("afklist")
            .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "afklist"), PermissionLevel.ALL))
            .executes(LimitedAFK::listAfkCmd));
      
      dispatcher.register(literal("playtime")
            .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "playtime"), PermissionLevel.ALL))
            .executes(LimitedAFK::playtimeCmd)
            .then(argument("player", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> CommandRegisterCallback.getPlaytimePlayerSuggestions(ctx, builder)))
                  .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "playtime.others"), PermissionLevel.GAMEMASTERS))
                  .executes(context -> LimitedAFK.playtimePlayerCmd(context, getString(context, "player"))))
            .then(literal("all")
                  .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "playtime.all"), PermissionLevel.GAMEMASTERS))
                  .executes(LimitedAFK::playtimeAllCmd))
            .then(literal("actions")
                  .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "playtime.actions"), PermissionLevel.GAMEMASTERS))
                  .then(argument("player", player())
                        .executes(context -> LimitedAFK.actionsPlayerCmd(context, getPlayer(context, "player")))))
      );
      
      dispatcher.register(literal("afklevel")
            .then(literal("set")
                  .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "afklevel.set"), PermissionLevel.GAMEMASTERS))
                  .then(argument("player", word()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> CommandRegisterCallback.getPlayerSuggestions(ctx, builder)))
                        .then(argument("level", string()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> EnumConfigValue.getEnumSuggestions(ctx, builder, LimitedAFK.AFKLevel.class)))
                              .executes(context -> LimitedAFK.setAfkLevel(context, getString(context, "player"), EnumConfigValue.parseEnum(getString(context, "level"), LimitedAFK.AFKLevel.class))))))
            .then(literal("get")
                  .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "afklevel.get"), PermissionLevel.GAMEMASTERS))
                  .then(argument("player", word()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> CommandRegisterCallback.getPlayerSuggestions(ctx, builder)))
                        .executes(context -> LimitedAFK.getAfkLevel(context, getString(context, "player")))))
            .then(literal("reset")
                  .requires(PermissionPredicates.require(Identifier.fromNamespaceAndPath(LimitedAFK.MOD_ID, "afklevel.reset"), PermissionLevel.GAMEMASTERS))
                  .then(argument("player", word()).suggests(SuggestionProviders.serverOnly((server, ctx, builder) -> CommandRegisterCallback.getPlayerSuggestions(ctx, builder)))
                        .executes(context -> LimitedAFK.resetAfkLevel(context, getString(context, "player")))))
      );
      
      dispatcher.register(LimitedAFK.CONFIG.generateCommand("limitedafk", ""));
   }
}
