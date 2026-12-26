package me.g255.arc.client.utils.player;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.network.PlayerListEntry;
import me.g255.arc.client.Mc;

public class PlayerListEntryPlayerHelper implements ArgumentType {
   public static boolean isCommand3;

   public static PlayerListEntryPlayerHelper createCommand7() {
      return new PlayerListEntryPlayerHelper();
   }

   public static String executeCommand18(CommandContext commandContext, String str) {
      return (String)commandContext.getArgument(str, String.class);
   }

   public String createCommand8(StringReader stringReader) throws CommandSyntaxException {
      return stringReader.readString();
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      String[] command61 = commandContext.getInput().split(" ");
      Iterator command62 = Mc.client.player.networkHandler.getPlayerList().iterator();

      label26:
      while (command62.hasNext()) {
         String str = ((PlayerListEntry)command62.next()).getProfile().getName();
         int command63 = command61.length;
         int command64 = 0;

         while (true) {
            if (command64 >= command63) {
               continue label26;
            }

            String index268 = command61[command64];
            if (index268.isBlank()) {
               break;
            }

            String text5 = str.toLowerCase();
            String text6 = index268.toLowerCase();
            if (text5.startsWith(text6)) {
               break;
            }

            command64++;
         }

         suggestionsBuilder.suggest(str);
      }

      return suggestionsBuilder.buildFuture();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.createCommand8(stringReader);
   }
}
