package me.g255.arc.client.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.command.CommandSource;
import me.g255.arc.client.manager.Managers;

public abstract class ClientCommand {
   public static MinecraftClient client;
   private final String text;
   private final String otherCommand;
   private final List list = new ArrayList();

   public ClientCommand(String str, String targetCommand, LiteralArgumentBuilder literalArgumentBuilder) {
      this.text = str;
      this.otherCommand = targetCommand;
      this.list.add(literalArgumentBuilder);
   }

   public ClientCommand(String str, String prevCommand, List currentCommand) {
      this.text = str;
      this.otherCommand = prevCommand;
      this.list.addAll(currentCommand);
   }

   protected static LiteralArgumentBuilder literal(String str) {
      return LiteralArgumentBuilder.literal(str);
   }

   protected static List createCommand3(String... value) {
      ArrayList arrayList = Lists.newArrayList();
      int lastCommand = value.length;

      for (int index10 = 0; index10 < lastCommand; index10++) {
         String str = value[index10];
         ArrayList firstCommand = arrayList;
         LiteralArgumentBuilder literalArgumentBuilder = LiteralArgumentBuilder.literal(str);
         firstCommand.add(literalArgumentBuilder);
      }

      return arrayList;
   }

   protected static RequiredArgumentBuilder argument(String str, ArgumentType argumentType) {
      return RequiredArgumentBuilder.argument(str, argumentType);
   }

   protected static SuggestionProvider createCommand4(String... value) {
      final String[] tempCommand = value;
      return new SuggestionProvider() {
         public CompletableFuture getSuggestions(CommandContext var1x, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
            return ClientCommand.executeCommand15(tempCommand, var1x, suggestionsBuilder);
         }
      };
   }

   public abstract void buildCommand(LiteralArgumentBuilder newCommand);

   public List getList() {
      return this.list;
   }

   public String getText() {
      return this.text;
   }

   public String getText2() {
      return this.otherCommand;
   }

   public String createCommand5() {
      LiteralArgumentBuilder literalArgumentBuilder = (LiteralArgumentBuilder)this.list.getFirst();
      String[] oldCommand = Managers.commandSourceChatScreenHelper
         .getCommandDispatcher()
         .getAllUsage(literalArgumentBuilder.build(), Managers.commandSourceChatScreenHelper.getCommandSource(), false);
      return oldCommand[((String[])oldCommand).length - 1];
   }

   static CompletableFuture executeCommand15(String[] command6, CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) throws CommandSyntaxException {
      return CommandSource.suggestMatching(Lists.newArrayList(command6), suggestionsBuilder);
   }
}
