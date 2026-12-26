package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.chat.ChatUtils;

public class SaveCommand extends ClientCommand {
   public SaveCommand() {
      super("Save", "Saves the current config", literal("save"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(SaveCommand::executeCommand3);
   }

   private static int executeCommand3(CommandContext commandContext) throws CommandSyntaxException {
      Bootstrap.clientPaths.setThread();
      ChatUtils.sendMessage("Saved client config!");
      return 1;
   }
}
