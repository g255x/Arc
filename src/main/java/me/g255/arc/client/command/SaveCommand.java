package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.chat.ChatUtils;

public class SaveCommand extends ClientCommand {
   public SaveCommand() {
      super("Save", "Saves the current config", aep("save"));
   }

   @Override
   public void aet(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(SaveCommand::Cz);
   }

   private static int Cz(CommandContext commandContext) throws CommandSyntaxException {
      Bootstrap.clientPaths.anY();
      ChatUtils.UB("Saved client config!");
      return 1;
   }
}
