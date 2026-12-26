package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.manager.Managers;
import me.g255.arc.client.utils.KeyCodeUtils;
import me.g255.arc.client.utils.chat.ChatUtils;

public class PrefixCommand extends ClientCommand {
   public PrefixCommand() {
      super("Prefix", "Allows you to change the chat command prefix", literal("prefix"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      LiteralArgumentBuilder command38 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argument("prefix", StringArgumentType.string()).executes(PrefixCommand::executeCommand25));
      Command command2 = PrefixCommand::executeCommand24;
      command38.executes(command2);
   }

   private static int executeCommand24(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Please provide a new prefix!");
      return 1;
   }

   private static int executeCommand25(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "prefix");
      if (str.length() > 1) {
         ChatUtils.sendError("Prefix can only be one character!");
         return 0;
      } else {
         int command39 = KeyCodeUtils.computeKey(str);
         Managers.commandSourceChatScreenHelper.computeValue4(str, command39);
         ChatUtils.sendMessage("Command prefix changed to §s" + str);
         return 1;
      }
   }
}
