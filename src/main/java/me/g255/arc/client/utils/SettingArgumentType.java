package me.g255.arc.client.utils;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import me.g255.arc.client.module.ModuleBase;
import me.g255.arc.client.setting.Setting;

public class SettingArgumentType implements ArgumentType {
   private final ModuleBase moduleBase;

   private SettingArgumentType(ModuleBase moduleBase2) {
      this.moduleBase = moduleBase2;
   }

   public static SettingArgumentType createModule15(ModuleBase moduleBase2) {
      return new SettingArgumentType(moduleBase2);
   }

   public static Setting executeModule16(CommandContext commandContext) {
      return (Setting)commandContext.getArgument("setting", Setting.class);
   }

   public Setting createModule16(long module411, StringReader stringReader) throws CommandSyntaxException {
      String str = stringReader.readString();
      Iterator module412 = this.moduleBase.createSetting35().iterator();

      while (module412.hasNext()) {
         Setting module413 = (Setting)module412.next();
         if (!module413.getText().equalsIgnoreCase("Enabled")
            && !module413.getText().equalsIgnoreCase("Keybind")
            && !module413.getText().equalsIgnoreCase("Hidden")
            && !module413.getText().equalsIgnoreCase("Notify")
            && module413.getText().equalsIgnoreCase(str)) {
            if (module413 != null) {
               return module413;
            }
            break;
         }
      }

      throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(stringReader, null);
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      Iterator module414 = this.moduleBase.createSetting35().iterator();

      while (module414.hasNext()) {
         Setting module415 = (Setting)module414.next();
         if (!module415.getText().equalsIgnoreCase("Enabled") && !module415.getText().equalsIgnoreCase("Keybind") && !module415.getText().equalsIgnoreCase("Hidden")) {
            suggestionsBuilder.suggest(module415.getText().toLowerCase());
         }
      }

      return suggestionsBuilder.buildFuture();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.createModule16(27655861953593L, stringReader);
   }
}
