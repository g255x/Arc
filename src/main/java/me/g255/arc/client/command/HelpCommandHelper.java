package me.g255.arc.client.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import me.g255.arc.client.manager.Managers;

public class HelpCommandHelper implements ArgumentType {
   public static HelpCommandHelper createCommand10() {
      return new HelpCommandHelper();
   }

   public static ClientCommand executeCommand27(CommandContext commandContext) {
      return (ClientCommand)commandContext.getArgument("command", ClientCommand.class);
   }

   public ClientCommand createCommand11(StringReader stringReader, long command29) throws CommandSyntaxException {
      String str = stringReader.readString();
      ClientCommand clientCommand = Managers.commandSourceChatScreenHelper.computeValue3(str.toLowerCase());
      if (clientCommand == null) {
         throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(stringReader, null);
      } else {
         return clientCommand;
      }
   }

   public CompletableFuture listSuggestions(CommandContext commandContext, SuggestionsBuilder suggestionsBuilder) {
      Iterator command30 = Managers.commandSourceChatScreenHelper.getList().iterator();

      while (command30.hasNext()) {
         ClientCommand clientCommand = (ClientCommand)command30.next();
         suggestionsBuilder.suggest(clientCommand.getText().toLowerCase());
      }

      return suggestionsBuilder.buildFuture();
   }

   public Object parse(StringReader stringReader) throws CommandSyntaxException {
      return this.createCommand11(stringReader, 41277685980762L);
   }
}
