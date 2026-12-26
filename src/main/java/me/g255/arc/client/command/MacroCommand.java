package me.g255.arc.client.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import me.g255.arc.client.Bootstrap;
import me.g255.arc.client.utils.chat.ChatUtils;

public class MacroCommand extends ClientCommand {
   public MacroCommand() {
      super("Macro", "Creates a new macro preset", literal("macro"));
   }

   @Override
   public void buildCommand(LiteralArgumentBuilder literalArgumentBuilder) {
      RequiredArgumentBuilder command36 = (RequiredArgumentBuilder)argument("save/load", StringArgumentType.string())
         .suggests(createCommand4("save", "load"))
         .then(argument("macro_name", StringArgumentType.string()).executes(MacroCommand::executeCommand39));
      Command command2 = MacroCommand::executeCommand38;
      ArgumentBuilder argumentBuilder = command36.executes(command2);
      LiteralArgumentBuilder literalArgumentBuilder2 = (LiteralArgumentBuilder)literalArgumentBuilder.then(argumentBuilder);
      command2 = this::executeCommand37;
      literalArgumentBuilder2.executes(command2);
   }

   private int executeCommand37(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Invalid usage! Usage: " + this.createCommand5());
      return 1;
   }

   private static int executeCommand38(CommandContext commandContext) throws CommandSyntaxException {
      ChatUtils.sendError("Must provide a macro to load!");
      return 1;
   }

   private static int executeCommand39(CommandContext commandContext) throws CommandSyntaxException {
      String str = StringArgumentType.getString(commandContext, "save/load");
      String command37 = StringArgumentType.getString(commandContext, "macro_name");
      if (str.equalsIgnoreCase("save")) {
         Bootstrap.clientPaths.createConfig20(command37);
         ChatUtils.sendMessage("Saved macro: §s" + command37);
      } else if (str.equalsIgnoreCase("load") && Bootstrap.clientPaths.isConfig12(command37)) {
         ChatUtils.sendMessage("Loaded macro: §s" + command37);
      }

      return 1;
   }
}
