package me.g255.arc.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.chat.ChatUtils;

public class LoadCommand extends ClientCommand {
   public static boolean lastIsCommand;

   public LoadCommand() {
      super("Load", "Loads the current config", literal("load"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      literalArgumentBuilder.executes(LoadCommand::executeCommand6);
   }

   private static int executeCommand6(CommandContext commandContext) throws CommandSyntaxException {
      Bootstrap.clientPaths.createConfig17();
      ChatUtils.sendMessage("Loaded client config!");
      return 1;
   }
}
