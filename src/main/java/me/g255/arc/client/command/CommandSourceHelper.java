package me.g255.arc.client.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.command.CommandSource;
import me.g255.arc.client.config.ConfigContainer;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.module.ModuleBase;

public class CommandSourceHelper implements ArgumentType {
   public static boolean targetIsModule;
   private static final String prevModule = "%s-module";

   public static CommandSourceHelper createModule4() {
      return new CommandSourceHelper();
   }

   public static ModuleBase executeModule7(CommandContext commandContext) {
      return (ModuleBase)commandContext.getArgument("module", ModuleBase.class);
   }

   public ModuleBase createModule5(long module188, StringReader stringReader) throws CommandSyntaxException {
      String str = stringReader.readString();
      Object[] module189 = new Object[]{str.toLowerCase()};
      String module190 = String.format("%s-module", module189);
      ModuleBase moduleBase = Managers.moduleManager.createModule10(module190);
      if (moduleBase == null) {
         throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(stringReader, null);
      } else {
         return moduleBase;
      }
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      Stream module191 = Managers.moduleManager.createModule11().stream();
      Function function2 = new Function() {
         @Override
         public Object apply(Object commandContext) {
            return ((ConfigContainer)commandContext).getText2();
         }
      };
      return CommandSource.suggestMatching(module191.map(function2), suggestionsBuilder);
   }

   public Collection getExamples() {
      Stream command7 = Managers.moduleManager.createModule11().stream();
      Function function2 = new Function() {
         @Override
         public Object apply(Object command8) {
            return ((ConfigContainer)command8).getText2();
         }
      };
      return command7.map(function2).limit(10L).toList();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.createModule5(40074129044734L, stringReader);
   }
}
